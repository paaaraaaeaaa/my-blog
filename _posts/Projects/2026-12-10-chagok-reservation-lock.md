---
layout: single
title: "확인하고 저장했는데 예약이 두 건 — 행 잠금 순서와 격리 수준으로 동시 예약 막기"
excerpt: "확인하고 저장하는 예약 코드가 동시 요청에서는 두 건을 모두 저장할 수 있어, 행 잠금·READ COMMITTED·id 순 잠금으로 막고 FK 공유 잠금이 만든 교착까지 테스트로 잡았다. 그리고 이 주제가 정비소 현장에서 얼마나 급했는지 돌아봤다."
date: 2026-12-10
categories: [Projects]
module: 3
type: practice
topic: "차곡 연동기"
level_order: 2
tags: [spring, mysql, 동시성, jpa, 테스트]
comments: true
toc: true
toc_sticky: true
mermaid: true
---

## 들어가며 (Situation)

[차곡]({{ site.baseurl }}{% post_url Projects/2026-12-10-chagok %})에서 내가 맡은 예약 백엔드의 기본 규칙은 두 가지였다. 예약을 저장하기 전에 확인한다.

| 규칙 | 확인 | 걸리면 |
|------|------|--------|
| R3 · 차량 | 그 차량에 아직 끝나지 않은 **유효 예약**이 있는가 | 409 `RESERVATION_ACTIVE_EXISTS` + 기존 예약 번호 |
| R15 · 정비사 | 같은 담당 정비사에게 **같은 시작 시각**의 예약이 있는가 | 409 `MECHANIC_SLOT_CONFLICT` + 기존 예약 번호 |

화면은 409와 함께 온 예약 번호로 겹친 예약을 바로 열어 준다. 사장이 "왜 안 되지?"를 찾아다니지 않게 하려는 설계였다.

이 규칙은 P0-핵심 단계에서 이미 구현되어 있었다. 이 글은 그 다음, 11/29~30에 이슈 #156으로 다룬 **동시 요청** 이야기다.

## 문제 상황 (Task)

확인하고 저장하는 코드는 순서대로 읽으면 맞다. 문제는 두 요청이 **거의 동시에** 들어올 때다.

```mermaid
sequenceDiagram
    participant A as 요청 A (사장)
    participant DB as MySQL
    participant B as 요청 B (정비사)
    A->>DB: 이 차량 유효 예약 있나?
    B->>DB: 이 차량 유효 예약 있나?
    DB-->>A: 없음
    DB-->>B: 없음
    A->>DB: 예약 저장
    B->>DB: 예약 저장
    Note over DB: 같은 차량에 유효 예약 2건
```

🔴 둘 다 "충돌 없음"을 보고 둘 다 저장한다. 확인과 저장 사이에 다른 요청이 끼어들 틈이 있기 때문이다(check-then-act 경쟁).

과제와 제약은 이랬다.

- 새 예약끼리의 경쟁에서 **정확히 하나만** 성공하고, 늦은 쪽은 500이 아니라 **이유가 담긴 409**를 받아야 한다.
- API 응답·스키마·에러 코드는 바꾸지 않는다 (프론트와 계약이 이미 맞춰져 있었다).
- 다른 도메인(`account`)의 코드는 그 도메인의 `api` 패키지를 통해서만 부른다 (팀 구조 규칙).

## 해결 과정 (Action)

### 1. 세 가지 방법 비교

| 방법 | 맞는 곳 | 이번 문제에서의 한계 |
|------|---------|---------------------|
| 낙관적 잠금 (`@Version`) | **기존 예약을 고칠 때** (같은 행을 두 사람이 수정) | 새 예약끼리는 서로 다른 새 행이라 비교할 버전이 없다 |
| DB 유일 제약 (UNIQUE) | 같은 값이 두 번 들어오면 안 될 때 | "**아직 끝나지 않은** 예약만 한 건"처럼 상태에 따라 달라지는 조건은 단순 유일 제약으로 표현하기 어렵다 |
| 비관적 잠금 (행 잠금) | 확인 전에 관련 행을 잠가 줄을 세울 때 | 같은 차량·같은 정비사 요청이 잠깐 기다린다. 잠그는 순서가 어긋나면 교착 |

차곡은 이미 `@Version`을 쓰고 있었다. 같은 예약을 두 사람이 동시에 고치면 하나는 409 `CONCURRENT_MODIFICATION`을 받는다(R8). 하지만 이번 문제는 "새 예약 둘"이라 버전이 도와줄 수 없었다.

🟢 그래서 **관련 행을 먼저 잠그고, 잠근 뒤에 다시 확인하는** 방식을 골랐다(결정 D-88). 정비소 규모에서 같은 차량에 동시 요청이 오는 일은 드물어서, 잠깐 기다리는 비용은 무시할 만하다고 판단했다.

### 2. 무엇을 잠그나 — 차량 행과 직원 행

규칙 R3는 "같은 차량", R15는 "같은 담당"이 기준이다. 그래서 **차량 행**과 **담당 직원 행**을 잠근다. 예약 행이 아니라 그 부모 행을 잠그는 이유는, 아직 없는 새 예약 행은 잠글 수 없기 때문이다.

```java
// StaffRepository (account 도메인 내부)
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Staff> findForUpdateByIdAndShopId(Long id, Long shopId);
```

`PESSIMISTIC_WRITE`는 MySQL에서 `SELECT ... FOR UPDATE`가 된다. 조건에 `shopId`를 넣어 다른 정비소의 직원 행은 잠글 수도 없게 했다(정비소 격리). 예약 도메인은 이걸 직접 부르지 않고 `account.api`의 `StaffReader.lockForAssignment(shopId, staffId)`를 통해 부른다. 기존 메서드 시그니처는 건드리지 않고 **추가만** 했다.

### 3. 잠갔는데도 두 건 — REPEATABLE READ의 스냅샷

잠금만 넣고 끝이 아니었다. MySQL InnoDB의 기본 격리 수준은 **REPEATABLE READ**다. 이 수준에서 일반 `SELECT`는 트랜잭션에서 처음 읽은 시점의 **스냅샷**을 계속 본다.

```mermaid
sequenceDiagram
    participant A as 요청 A
    participant DB as MySQL (REPEATABLE READ)
    participant B as 요청 B
    A->>DB: 차량 행 FOR UPDATE (잠금 획득)
    B->>DB: 차량 행 FOR UPDATE (대기)
    A->>DB: 확인 → 없음, 예약 저장, 커밋
    DB-->>B: 잠금 획득
    B->>DB: 확인 조회 (스냅샷 기준)
    DB-->>B: 없음 (A의 커밋이 안 보임)
    B->>DB: 예약 저장 → 2건
```

🔴 B는 잠금을 기다렸다가 얻었지만, 확인 조회는 **B의 트랜잭션이 처음 읽은 시점**을 본다. 그 시점에는 A의 예약이 없었다. 특히 예약 변경(API 19)은 잠금 전에 예약을 먼저 읽기 때문에 스냅샷이 일찍 만들어졌다.

🟢 그래서 예약 등록(16)과 변경(19) **두 트랜잭션만** 격리 수준을 READ COMMITTED로 내렸다. 이 수준에서는 조회할 때마다 그 순간의 최신 커밋을 읽으므로, 잠금 뒤의 확인이 A가 커밋한 예약을 본다.

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public ReservationCreateResponse create(long shopId, long staffId, ReservationCreateRequest request) {
    VehicleRef vehicle = customerWriter.getOwnedVehicleForVisit(shopId, vehicleId); // ① 차량 행 잠금
    // ... 30분 단위·항목·담당 검증 ...
    lockStaffRows(shopId, assigneeId, staffId);                                    // ② 직원 행 잠금 (id 순)
    requireActiveAssigneeLocked(shopId, assigneeId);
    requireNoActiveReservation(shopId, vehicleId, null);                           // ③ 잠근 뒤 다시 확인 (R3)
    requireNoSlotConflict(shopId, assigneeId, reservedAt, slotCount, null);        //    (R15)
    // ④ 통과하면 저장
}
```

(`ReservationService.create`에서 흐름에 필요한 줄만 옮겼다. 이후 팀원 작업으로 영업시간 확인과 정비소 공유 잠금이 ①과 ② 사이에 추가됐다.)

⚠️ 앱 전체의 격리 수준을 바꾸지 않은 이유: 다른 트랜잭션은 REPEATABLE READ를 전제로 짠 곳이 있을 수 있었다. 영향 범위를 "잠금 뒤에 다시 읽어야 하는" 두 곳으로 좁혔다.

### 4. 리뷰에서 나온 교착 — FK가 거는 공유 잠금

PR을 올리기 전 팀 공용 에이전트 `chagok-pr-reviewer`로 1차 리뷰를 돌렸고, **major 3건**이 나왔다. 그중 가장 중요한 것이 교착이었다.

처음 구현은 **담당 직원 행만** 잠갔다. 그런데 예약 행을 INSERT하면 `created_by_staff_id`(등록자) 외래 키를 검사하면서 **등록자 직원 행에 공유 잠금**이 걸린다. 그래서 이런 두 요청이 동시에 오면 서로를 기다렸다.

| 요청 | 등록자 | 담당 |
|------|--------|------|
| A | 사장 P | 정비사 Q에게 맡김 |
| B | 정비사 Q | 사장 P에게 맡김 |

```mermaid
sequenceDiagram
    participant A as 요청 A (등록자 P, 담당 Q)
    participant DB as MySQL
    participant B as 요청 B (등록자 Q, 담당 P)
    A->>DB: Q 행 FOR UPDATE (획득)
    B->>DB: P 행 FOR UPDATE (획득)
    A->>DB: INSERT → FK가 P 행 공유 잠금 요청 (대기)
    B->>DB: INSERT → FK가 Q 행 공유 잠금 요청 (대기)
    Note over DB: 교착 → 한쪽 500
```

🟢 해결은 **담당과 등록자 두 직원 행을 id 오름차순으로 먼저 잠그는 것**이었다. 모두가 같은 순서로 잠그면 서로 엇갈려 기다리는 고리가 생기지 않는다.

```java
private void lockStaffRows(long shopId, long assigneeId, long requesterId) {
    long first = Math.min(assigneeId, requesterId);
    long second = Math.max(assigneeId, requesterId);
    staffReader.lockForAssignment(shopId, first);
    if (second != first) {
        staffReader.lockForAssignment(shopId, second);
    }
}
```

잠그는 순서는 항상 **차량 → 직원(id 순)**으로 고정했다. 예약 변경에서 담당을 바꾸는 재배정이면, 이력의 `changed_by_staff_id` FK 때문에 요청자 행도 같은 방식으로 함께 잠갔다.

### 5. 테스트 — 동시에 출발시키고, 되돌리면 실패하는지

동시성 테스트는 "운 좋게 통과"하기 쉽다. 그래서 두 가지를 지켰다.

첫째, 두 요청을 **같은 순간에 출발**시켰다. 스레드 둘이 준비를 마칠 때까지 기다렸다가 한 번에 풀어 준다.

```java
private List<Outcome> race(Callable<Outcome> first, Callable<Outcome> second) throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    // 두 작업 모두 ready.countDown() 후 start.await() 에서 기다린다
    // ...
    start.countDown();   // 동시에 출발
    // 두 결과를 모은다
}
```

| 시나리오 | 상황 | 기대 (각 8라운드) |
|----------|------|-------------------|
| R30 | 같은 차량에 등록 두 건 (요청자·담당이 서로 다름) | 200 하나, 409 `RESERVATION_ACTIVE_EXISTS` 하나, 유효 예약 1건 |
| R31 | 같은 담당·같은 시각 등록 두 건 (다른 고객 차량) | 200 하나, 409 `MECHANIC_SLOT_CONFLICT` 하나 |
| R32 | 지난 예약을 오늘 이후로 옮기는 변경 + 같은 차량 등록 | 하나만 성공, 유효 예약 1건 |
| 교착 | 사장→정비사, 정비사→사장 맡기기 동시 등록 | 둘 다 200 |

R30은 요청자와 담당을 서로 다른 직원으로 두었다. 같은 직원이면 직원 행 잠금 때문에 줄을 서서, 차량 잠금이 없어도 통과해 버리기 때문이다.

둘째, **고친 코드를 되돌리면 테스트가 실패하는지** 확인했다.

| 되돌린 것 | 결과 |
|-----------|------|
| 전체 수정을 develop 버전으로 | R30·R31·R32 **실패** |
| 등록·변경의 차량 잠금만 | R30·R32 **실패** |
| 요청자 직원 행 잠금만 | 교착 테스트 **실패** |

💡 되돌려서 실패하지 않는 테스트는 아무것도 지키지 않는다. 1편의 시간대 테스트와 같은 원칙이다.

리뷰 반영 뒤 로컬에서 `./gradlew build dbTest` 전체 840건이 실패 0으로 통과했다. 840은 동시 요청 수가 아니라 **전체 테스트 수**다. 근거 문서 PR(chagok-docs #254, D-88과 시나리오 R30~R32)이 도메인관리 리뷰를 통과한 뒤에 머지했다(11/30).

### 6. 내가 고치지 않은 것, 팀원이 이어서 고친 것

PR 본문의 "단순화 기록"에 남은 위험을 적었다.

- 이론상 남은 교착: 같은 예약에 재배정(19)과 정정(40)이 세 번째 요청과 겹치는 **3자 경합**. 발생 가능성이 낮아 이번에 고치지 않았고, 생기면 500이다.
- 변경 시 위험: 다른 곳에서 직원 행을 차량보다 먼저 잠그면 교착이 생길 수 있다. 순서 "차량 → 직원"을 지켜야 한다.

이후 두 가지가 팀원(최은정 님) 작업으로 이어졌다. 내 기여와 구분해서 적는다.

| PR | 내용 |
|----|------|
| backend #266 | 정비사 규칙을 "같은 시작 시각"에서 **소요 시간(30분 × 1~4칸) 겹침**까지 확장 |
| backend #318 | 영업시간 기능과 맞물린 **3자 교착(DL-1) 제거** — 담당만 바꾸는 변경도 직원 잠금 전에 정비소 공유 잠금 |

### 7. 그런데, 이게 가장 급한 일이었나

개인 발표에서 이 주제(3쪽 예약 충돌 확인 설계, 4쪽 행 잠금 비교)로 발표했고, 두 가지 지적을 받았다.

- 🔴 **3쪽: 우선순위로 보면 거의 마지막이다.** 사장이 전화로 예약을 받는 1~5인 정비소에서 같은 차량 예약이 같은 순간에 두 번 들어오는 일은 드물다. 그 시간에 **예약 취소** 같은 기능을 넣는 편이 사장에게 더 쓸모 있었을 것이다.
- 🔴 **4쪽: 도메인을 바꿀 필요가 있다.** 행 잠금이 빛나는 문제는 동시 요청이 많은 곳이다. 정비소 전화 예약이라는 도메인에서는 이 기술 선택의 가치가 잘 드러나지 않았다.

돌아보면 맞는 말이었다. 기술적으로 어렵고 테스트로 증명하기 좋은 문제를 골랐지만, **현장에서 얼마나 자주 일어나는 사고인지**를 먼저 묻지 않았다. 강사님 리포트에서 "꼭 고칠 것" 1순위로 꼽힌 것도 동시 예약이 아니라 **느린 네트워크에서 방문 기록 저장을 두 번 누르는 일**이었다. 같은 "두 번 들어오는 요청" 문제인데, 현장에서는 이쪽이 훨씬 흔하다.

## 결과 (Result)

| 항목 | Before | After |
|------|--------|-------|
| 같은 차량 동시 등록 | 둘 다 저장될 수 있음 | 하나만 200, 나머지 409 (8라운드 × 3 시나리오) |
| 서로 맡기는 동시 등록 | 교착 → 500 | 둘 다 200 |
| 늦은 요청이 보는 데이터 | 트랜잭션 시작 시점 스냅샷 | 잠금 뒤 최신 커밋 (16·19만 READ COMMITTED) |
| API·스키마·에러 코드 | — | 변경 없음 |
| 강사님 실측 (12/09) | — | 같은 정비사·같은 시각 동시 5건 중 1건만 성공, 나머지 이유가 담긴 409, 500 없음 |

- 잠금은 "건다"로 끝나지 않는다. **무엇을, 어떤 순서로, 어떤 격리 수준에서** 다시 읽는지까지 맞아야 한다.
- 외래 키처럼 내가 쓰지 않은 잠금도 교착의 재료가 된다. 리뷰 에이전트가 이걸 먼저 짚었고, 테스트로 재현해 확인했다.
- 가장 크게 배운 것은 기술 밖에 있었다. **좋은 문제를 푸는 것보다 급한 문제를 고르는 것**이 먼저다.

## 더 학습하면 좋은 개념

- **MySQL InnoDB 잠금 (레코드·갭·넥스트키 락, FK 공유 잠금)** — 이번 교착의 원인인 "FK 검사가 부모 행에 거는 공유 잠금"을 정확히 이해할 수 있다.
- **트랜잭션 격리 수준과 일관된 읽기 (Consistent Nonlocking Reads)** — REPEATABLE READ의 스냅샷이 언제 만들어지는지, `FOR UPDATE`가 왜 최신 값을 읽는지.
- **멱등성 키 (Idempotency-Key)** — 같은 사용자의 재시도를 한 번으로 만드는 방법. 강사님이 1순위로 꼽은 방문 기록 중복 저장의 해법이다.
- **분산 락과 큐 기반 직렬화** — 서버가 여러 대가 되거나 동시 요청이 훨씬 많은 도메인이라면 DB 행 잠금 대신 무엇을 쓰는지. "도메인을 바꿔 보라"는 피드백과 이어진다.

## 참고 자료

- [MySQL 8.0 Reference - Transaction Isolation Levels](https://dev.mysql.com/doc/refman/8.0/en/innodb-transaction-isolation-levels.html)
- [MySQL 8.0 Reference - Locking Reads (SELECT ... FOR UPDATE)](https://dev.mysql.com/doc/refman/8.0/en/innodb-locking-reads.html)
- [MySQL 8.0 Reference - Deadlocks in InnoDB](https://dev.mysql.com/doc/refman/8.0/en/innodb-deadlocks.html)
- [Jakarta Persistence - LockModeType](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/lockmodetype)
- [Spring Framework - Transaction Isolation (@Transactional)](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)
- [차곡 backend PR #159](https://github.com/OneMonthproJect/chagok-backend/pull/159) · [docs PR #254 (D-88)](https://github.com/OneMonthproJect/chagok-docs/pull/254)
