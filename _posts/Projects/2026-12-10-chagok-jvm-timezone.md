---
layout: single
title: "10시 예약이 새벽 1시로 보였다 — JVM 기본 시간대 하나가 빠져 있었다"
excerpt: "시연 시드에 10:00으로 넣은 예약이 UTC 환경에서만 01:00으로 읽혔고, 원인은 실행 환경에 맡겨 둔 JVM 기본 시간대였다. 임시 MySQL로 조건을 하나씩 바꿔 원인을 좁히고, 수정 전에는 실패하는 재발 방지 테스트로 고정했다."
date: 2026-12-10
categories: [Projects]
module: 3
type: practice
topic: "차곡 연동기"
level_order: 1
tags: [spring, mysql, timezone, hibernate, 테스트]
comments: true
toc: true
toc_sticky: true
mermaid: true
---

## 들어가며 (Situation)

[차곡 결과물 글]({{ site.baseurl }}{% post_url Projects/2026-12-10-chagok %})에서 소개한 예약 백엔드를 만들던 중, M2 통합 검증(11/26)을 앞둔 11/25의 일이다.

차곡은 시연을 위해 시드 SQL(`demo_seed.sql`)로 정비소·고객·차량·예약을 미리 넣어 두고, 빈 DB에서 시나리오를 처음부터 시연하는 방식을 썼다. 팀원이 그 시드를 HTTP로 확인하는 테스트(PR #63)를 올렸는데, CI에서 7개 중 2개가 실패했다.

## 문제 상황 (Task)

실패한 값은 이랬다.

| 시드에 넣은 시각 | 앱이 돌려준 `reservedAt` | 차이 |
|------------------|--------------------------|------|
| 오늘 10:00 | `…T01:00:00` | −9시간 |
| 어제 15:00 | `…T06:00:00` | −9시간 |

🔴 이상한 점이 세 가지였다.

- 예약의 **개수·순서·상태는 모두 맞고**, 시각 값만 틀렸다.
- 차이가 **정확히 9시간**이었다. 한국(UTC+9)과 UTC의 차이다.
- 앱 API로 저장한 예약은 어긋나지 않았다. **SQL로 직접 넣은 값만** 틀렸다.

그런데 앱의 시간 설정은 이미 서울로 맞춰 둔 상태였다.

| 설정 위치 | 값 |
|-----------|-----|
| `ClockConfig`의 `Clock` | `Asia/Seoul` |
| `application.yaml`의 `hibernate.jdbc.time_zone` | `Asia/Seoul` |
| JDBC URL의 `serverTimezone` | `Asia/Seoul` |

과제는 "설정을 다 서울로 했는데 왜 9시간이 밀리는가"를 찾고, 다시 생기지 않게 막는 것이었다. 팀원 PC는 한국 시간이라 재현되지 않았고, CI(GitHub Actions, UTC)에서만 드러났다.

## 해결 과정 (Action)

### 1. 쓰던 DB를 건드리지 않고 재현 환경 만들기

팀원 PC와 CI의 차이는 **시간대**뿐이라고 가정했다. 그래서 내 PC에 임시 MySQL 8을 따로 띄웠다(서버 시간대 UTC, 다른 포트). 쓰던 개발 DB는 건드리지 않고, 확인이 끝난 뒤 삭제했다.

⚠️ 재현 환경을 따로 만든 이유는, 쓰던 DB에서 시간대를 바꿔 보면 이미 저장된 값까지 섞여 원인을 가릴 수 없기 때문이다.

### 2. 조건을 하나씩만 바꿔 보기

DB 서버는 모두 UTC로 두고, **JVM 시간대만** 바꿔 가며 같은 시드 HTTP 테스트를 돌렸다.

| 조건 | 시드 HTTP 테스트 (7개) |
|------|------------------------|
| JVM UTC (CI와 같음) | 2개 실패, CI와 같은 값 |
| JVM Asia/Seoul (팀원 PC와 같음) | 모두 통과 |
| JVM UTC + 앱 시작 때 `TimeZone.setDefault(Asia/Seoul)` | 모두 통과 (시드 HTTP 테스트가 들어 있던 #63 브랜치의 전체 DB 테스트 71개도 통과) |

```mermaid
flowchart TB
    A["증상: 시각만 정확히 -9시간"] --> B{"앱으로 저장한 값도 틀리나?"}
    B -->|"아니오"| C["SQL로 직접 넣은 값만 틀림"]
    C --> D{"설정 3곳은?"}
    D -->|"모두 Asia/Seoul"| E{"JVM 시간대만 바꾸면?"}
    E -->|"UTC: 실패 / Seoul: 통과"| F["원인: JVM 기본 시간대가<br/>실행 환경에 맡겨져 있었다"]
```

💡 결론은 **JVM 기본 시간대**였다. 설정 세 곳은 서울인데, JVM 자체의 기본 시간대(`TimeZone.getDefault()`)만 실행 환경을 따랐다. 한국 PC에서는 그게 우연히 서울이라 문제가 숨어 있었고, UTC인 CI에서 드러났다.

### 3. 왜 SQL로 넣은 값만 틀렸나

MySQL의 `DATETIME`에는 시간대 정보가 없다. 벽시계 시각(`2026-11-25 10:00:00`)만 저장된다. 그런데 Java의 `LocalDateTime`과 JDBC의 `Timestamp` 사이를 오갈 때 변환 과정 어딘가에서 JVM 기본 시간대가 쓰인다.

- **앱으로 저장한 값**: 저장할 때와 읽을 때 같은 변환을 거친다. 둘 다 UTC 기준으로 틀어지니, 결과적으로 같은 값으로 돌아온다. 그래서 어긋나 보이지 않았다.
- **SQL로 직접 넣은 값**: 저장할 때 변환을 거치지 않았다. 읽을 때만 변환을 거치니 한쪽 방향으로 9시간이 밀렸다.

⚠️ 위 설명은 재현 결과(앱 저장 값은 정상, SQL 값만 −9시간, JVM 시간대만 바꾸면 사라짐)에 맞춘 내 이해다. Hibernate와 MySQL 드라이버의 변환 코드를 한 줄씩 따라가 확인하지는 않았다.

그래서 처음 시도한 "Hibernate·드라이버 설정만으로 맞추기"는 실패였다. `jdbc.time_zone`과 `serverTimezone`이 이미 서울인 상태에서 재현됐으니, 이 두 설정만으로는 SQL로 넣은 값까지 맞출 수 없었다.

### 4. 수정 — 앱이 시작할 때 한 번 고정

```java
@SpringBootApplication
public class ChagokApplication {

    static {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
    }

    public static void main(String[] args) {
        SpringApplication.run(ChagokApplication.class, args);
    }
}
```

| 고민 | 선택 | 이유 |
|------|------|------|
| 어디서 고정하나 | `main`이 아니라 `static` 블록 | `@SpringBootTest`처럼 `main`을 거치지 않고 시작하는 테스트에도 적용되게 |
| 실행 옵션(`-Duser.timezone`)으로 할까 | 코드로 고정 | 실행 환경(CI, Docker, 팀원 PC)마다 옵션을 챙기지 않아도 되게 |
| JVM 전체를 바꿔도 되나 | 된다 | 단일 서비스이고 모든 시각이 서울 기준이라 의도와 같다 |

운영 코드는 이 한 곳만 바꿨다. `ClockConfig`, `application.yaml`, JDBC URL은 이미 서울이라 건드리지 않았다. `ChagokApplication`은 공용 파일이라 형상관리(김동윤 님) 리뷰를 받았다.

### 5. 재발 방지 테스트 — 수정 전에 실패해야 의미가 있다

```java
@Test
@DisplayName("SQL 문자열로 넣은 DATETIME 10:00을 Hibernate가 10:00으로 읽는다 (9시간 어긋나지 않는다)")
void sqlLiteralDateTimeIsReadAsSameWallClock() {
    // ... 정비소·직원·고객·차량을 직접 넣는다 (시드에 의존하지 않고, 테스트 끝에 롤백)
    // 시드처럼 시각을 SQL 문자열로 직접 넣는다 (JDBC 바인딩을 거치지 않는다)
    jdbc.update("INSERT INTO reservation (..., reserved_at, ...) VALUES (..., '2026-11-25 10:00:00', ...)", ...);

    Reservation read = reservations.findById(reservationId).orElseThrow();

    assertThat(read.getReservedAt()).isEqualTo(LocalDateTime.of(2026, 11, 25, 10, 0));
}
```

(코드는 `JvmTimeZoneDbTest`에서 INSERT 컬럼을 줄여 옮긴 것이다.) 같은 클래스에 "JVM 기본 시간대가 `Asia/Seoul`인가"를 보는 테스트도 하나 더 넣었다.

🔴 이 테스트는 **한국 시간 PC에서는 수정이 없어도 통과한다.** 그래서 "통과했다"만으로는 아무것도 증명하지 못한다. UTC JVM에서 수정 전·후를 모두 돌렸다.

| 조건 (임시 MySQL 8, 서버 UTC) | 결과 |
|------------------------------|------|
| 수정 전, JVM UTC | 새 테스트 2개 **실패** — `expected 2026-11-25T10:00 but was 2026-11-25T01:00`, `expected "Asia/Seoul" but was "UTC"` |
| 수정 후, JVM UTC | 새 테스트 2개 통과 |
| 수정 후, 전체 DB 테스트, JVM UTC | 68개 통과 (#67 브랜치 기준, 시드 HTTP 테스트는 아직 없음) |
| 수정 후, 전체 DB 테스트, JVM Asia/Seoul | 68개 통과 |

⚠️ 68개는 PR 당시 **내 PC의 임시 MySQL**에서 돌린 결과다. PR을 올린 시점에는 CI 결과가 아직 없었고, 본문에도 "CI 확인 전"으로 적었다. CI에서 UTC 조건을 매번 확인하게 된 것은 아래 7절의 후속 작업 뒤다.

### 6. PR에 "확인하지 못한 것"을 따로 적었다

- 팀원 PC와 시연 환경에서 서버를 띄워 화면으로 확인하지는 않았다.
- 이미 UTC JVM으로 돌던 환경의 DB에 앱이 저장한 값이 있다면, 수정 뒤에는 다르게 보일 수 있다. 반영 전에 확인하라고 적었다.

💡 결과만큼 중요한 게 **어디까지 확인했는지**를 적는 일이었다. 개인 발표를 준비할 때도 "68개 통과, CI가 매번 실행"처럼 부풀린 문장을 찾아 "PR 당시 로컬 MySQL 검증"으로 고쳤다.

### 7. 고친 뒤에 생긴 두 번째 문제 — 테스트 JVM의 시작 시간대

머지 이틀 뒤(11/27), UTC인 CI에서 다른 문제가 나왔다. `LocalDate`가 **하루 전 날짜로 저장되고**, 테스트가 **실행 순서에 따라** 실패했다. 이영주 님이 정비 기록 수정 기능 PR(backend #115)을 하다가 원인을 찾아 함께 고쳤다.

- `static` 블록은 `ChagokApplication` 클래스가 로드될 때 실행된다. 그런데 테스트 실행에서는 그보다 먼저 만들어진 DB 연결이 있었고, 그 연결은 **UTC를 기억한 채**였다.
- 그래서 팀원의 수정은 테스트 JVM을 **처음부터** `Asia/Seoul`로 시작하는 것이었다(`build.gradle`의 모든 테스트 작업에 `user.timezone=Asia/Seoul`).

🔴 이 수정은 맞았지만, 내 재발 방지 테스트를 **무력하게** 만들었다. JVM이 처음부터 서울이면, `static` 블록이 없어도 `JvmTimeZoneDbTest`는 항상 통과한다. 5절에서 "수정 전에 실패해야 의미가 있다"고 한 바로 그 조건이 사라진 것이다.

🟢 그래서 같은 날 릴리스 리뷰 후속 PR(#122)에서 이 테스트를 **따로 떼어 냈다.**

```groovy
tasks.register('dbTest', Test) {
    // ...
    filter { excludeTestsMatching '*JvmTimeZoneDbTest' }   // 서울 JVM에서는 빼고
    finalizedBy 'tzTest'                                    // 끝나면 tzTest 가 이어서 돈다
}

// JvmTimeZoneDbTest 전용: JVM을 UTC로 시작해 static 블록이 없으면 실패하게 한다
tasks.register('tzTest', Test) {
    systemProperty 'user.timezone', 'UTC'
    filter { includeTestsMatching '*JvmTimeZoneDbTest' }
}
```

(`build.gradle`에서 관련 줄만 옮겼다.) 이제 나머지 테스트는 서울 JVM에서, 시간대 테스트 하나만 UTC JVM에서 돈다. `dbTest`를 돌리면 `tzTest`가 이어서 돌기 때문에 CI에서도 매번 UTC 조건이 확인된다.

```mermaid
flowchart LR
    A["PR 67: static 블록으로<br/>JVM 시간대 고정"] --> B["PR 115: 테스트 JVM을<br/>처음부터 서울로 시작"]
    B --> C["부작용: 시간대 테스트가<br/>항상 통과"]
    C --> D["PR 122: tzTest 분리<br/>UTC JVM에서만 실행"]
```

💡 테스트 하나를 지키려면 **그 테스트가 실패할 수 있는 조건**까지 함께 지켜야 했다. 다른 수정이 그 조건을 지워도 빌드는 초록색이라 아무도 모른다.

## 결과 (Result)

| 항목 | Before | After |
|------|--------|-------|
| UTC JVM에서 시드 10:00 예약 | `01:00`으로 읽힘 | `10:00` |
| 시드 HTTP 테스트 (UTC) | 7개 중 2개 실패 | 7개 통과 (앞선 실험 기준) |
| 운영 코드 변경 | — | 1곳 (`static` 블록 한 줄) |
| 재발 방지 | 없음 | UTC JVM에서 수정 전 실패·수정 후 통과하는 테스트 2개, CI에서는 `tzTest`로 UTC JVM 분리 실행 |

- 시간 설정은 "여러 곳을 서울로 맞췄다"로 끝나지 않는다. **값이 지나가는 모든 층**(JVM → 드라이버 → DB)의 기준이 같아야 한다.
- 개발자 PC에서만 통과하는 테스트는 위험하다. 버그가 숨어 있는 조건(UTC)을 일부러 만들어야 테스트가 의미를 가진다.
- 원인을 좁힐 때는 **조건을 하나씩만 바꿨다.** 임시 DB를 따로 띄운 것도 그 때문이다.

## 더 학습하면 좋은 개념

- **LocalDateTime vs Instant vs OffsetDateTime** — 시간대가 없는 벽시계 시각과 절대 시점의 차이. 어떤 값을 DB에 어떤 형태로 둘지 정하는 기준이 된다.
- **MySQL DATETIME과 TIMESTAMP** — `TIMESTAMP`는 세션 시간대로 변환되고 `DATETIME`은 그대로 저장된다. 이번 문제가 왜 `DATETIME`에서 생겼는지 이해할 수 있다.
- **Hibernate의 hibernate.jdbc.time_zone** — 이 설정이 어느 변환에 쓰이고 어디에는 안 쓰이는지. "설정했는데 왜 안 되나"의 답이 여기 있다.
- **해외 확장과 시간대 설계** — 강사님 리포트도 "해외 확장 때 오프셋이 필요하다는 전제를 결정 기록에 남겨 두라"고 했다. 지금은 서울 하나지만 UTC 저장 + 표시 변환으로 바꾸는 비용을 미리 알아 둘 만하다.

## 참고 자료

- [Java SE API - TimeZone.setDefault](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/TimeZone.html#setDefault(java.util.TimeZone))
- [MySQL 8.0 Reference - The DATE, DATETIME, and TIMESTAMP Types](https://dev.mysql.com/doc/refman/8.0/en/datetime.html)
- [MySQL 8.0 Reference - Time Zone Support](https://dev.mysql.com/doc/refman/8.0/en/time-zone-support.html)
- [Hibernate ORM User Guide - Date/Time 처리 (hibernate.jdbc.time_zone)](https://docs.hibernate.org/orm/current/userguide/html_single/Hibernate_User_Guide.html#basic-datetime)
- [차곡 backend 이슈 #65](https://github.com/OneMonthproJect/chagok-backend/issues/65) · [PR #67](https://github.com/OneMonthproJect/chagok-backend/pull/67) · [PR #122](https://github.com/OneMonthproJect/chagok-backend/pull/122)
- [Gradle 공식 문서 - Testing in Java (Test task, filter)](https://docs.gradle.org/current/userguide/java_testing.html)
