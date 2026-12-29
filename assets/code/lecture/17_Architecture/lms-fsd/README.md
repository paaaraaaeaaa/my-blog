# LMS로 읽는 Feature-Sliced Design

강좌 카드 아래의 **수강 신청** 버튼은 어디에 있을까? 화면에서는 카드 안에 보이지만, 코드에서는 세 곳이 역할을 나눈다. `CourseCard`는 강좌를 보여 주고, `EnrollCourseButton`은 신청을 처리한다. 두 컴포넌트를 연결하는 곳은 `CourseCatalog`다.

이 예제를 읽을 때는 **어떤 코드가 무엇을 알아야 하는가**를 기준으로 폴더를 따라가자. 아래 흐름은 완성본 기준이다. 학생용 시작 코드에는 일부 동작이 TODO로 남아 있다.

## 1. 파일 경로를 읽는 세 가지 질문

```text
src / features / enroll-course / model / use-enroll-course.ts
      레이어      슬라이스         세그먼트   파일
```

| 구분 | 질문 | 이 파일의 답 |
|---|---|---|
| 레이어 | 어떤 책임을 맡고 어디까지 참조할 수 있나? | `features`에서 사용자 행동을 처리한다. `entities`와 `shared`를 쓸 수 있다. |
| 슬라이스 | 어떤 업무를 함께 바꾸나? | `enroll-course`에 수강 신청 관련 코드를 모은다. |
| 세그먼트 | 그 안에서 어떤 일을 하나? | `model`에서 요청 상태와 성공 후 캐시 갱신을 관리한다. 같은 슬라이스의 `api`는 요청을 보내고 `ui`는 버튼을 그린다. |

`api`, `model`, `ui`는 필요할 때만 만든다. 예를 들어 `_pages/courses`에는 현재 `ui`만 있다. **App과 Shared는 슬라이스 없이 세그먼트로 바로 나눈다.** `shared/ui`의 `ui`와 `_app/layout`의 `layout`이 그 예다. [슬라이스와 세그먼트 공식 설명](https://feature-sliced.design/docs/reference/slices-segments)

## 2. 한 화면을 따라가며 레이어 구분하기

Next.js는 루트의 `app/`에서 URL을 찾는다. 이 프로젝트는 [Next.js 연동 가이드](https://feature-sliced.design/docs/guides/tech/with-nextjs)에 따라 FSD의 App과 Pages에 밑줄을 붙인다. `app/courses/page.tsx`가 `@/_pages/courses`를 연결한다. `@/`는 `src/`를 가리킨다.

| 위에서 아래로 | 이 프로젝트의 책임 | 대표 코드 |
|---|---|---|
| `_app` | 두 화면에 공통으로 적용할 레이아웃과 캐시 제공 | `RootLayout`, `QueryProvider` |
| `_pages` | 특정 주소에서 보여 줄 제목, 안내 문구와 본문 구성 | `CoursesPage`, `MyEnrollmentsPage` |
| `widgets` | 목록을 조회하고 각 항목에 맞는 행동을 연결 | `CourseCatalog`, `MyEnrollmentList` |
| `features` | 사용자의 수강 신청과 결제 처리 | `EnrollCourseButton`, `usePayEnrollment` |
| `entities` | 강좌, 수강, 결제의 데이터와 표현, 공통 판단 기준 | `Course`, `CourseCard`, `isCourseFull` |
| `shared` | 여러 업무에서 쓸 HTTP 통신, 표시 형식과 기본 UI | `http`, `formatWon`, `Button` |

**다른 슬라이스를 참조할 때는 아래 레이어로 향한다.** 중간 레이어는 건너뛰어도 된다. 예를 들어 위젯은 기능과 엔티티를 모두 가져올 수 있다. 이 프로젝트에서는 같은 레이어의 다른 슬라이스를 직접 참조하지 않는다. 한 슬라이스 내부에서는 상대 경로로 서로 연결한다. [레이어 공식 설명](https://feature-sliced.design/docs/reference/layers)

### 강좌 목록에서 실제로 가져오는 코드

```text
app/courses/page.tsx
└─ _pages/courses                 CoursesPage
   └─ widgets/course-catalog      CourseCatalog
      ├─ entities/course          CourseCard, courseQueries, isCourseFull
      └─ features/enroll-course   EnrollCourseButton
         ├─ entities/course       courseQueries
         ├─ entities/enrollment   enrollmentQueries
         └─ shared                ui, config, api 세그먼트
```

위 그림의 선은 소스 코드의 의존 관계다. 브라우저가 요청을 보내는 시간 순서는 5절에서 다룬다. 레이아웃과 일부 내부 파일은 그림에서 생략했다.

## 3. 카드에 버튼이 보여도 카드가 버튼을 가져올 필요는 없다

`entities/course/ui/course-card.tsx`는 `actionSlot`이라는 자리에 전달받은 React 요소를 그린다. 어떤 요소를 넣을지는 위젯이 정한다.

이 패턴은 내 수강 화면에서도 보인다. 아래는 `widgets/my-enrollment-list/ui/my-enrollment-list.tsx`에서 수강 한 건을 조립하는 부분이다.

```tsx
<EnrollmentRow
  key={enrollment.enrollmentId}
  enrollment={enrollment}
  actionSlot={
    <PayEnrollmentButton
      enrollmentId={enrollment.enrollmentId}
      payable={enrollment.status === "APPLIED"}
    />
  }
/>
```

- **마감 기준**은 강좌가 안다. 카드 문구와 버튼이 같은 `isCourseFull`을 사용한다. 실제 정원 검증은 서버가 맡는다.
- **신청 처리**는 기능이 안다. 버튼은 강좌 번호와 마감 여부만 받는다. 어느 카드에 표시되는지 몰라도 된다.
- **어떤 행동을 보여 줄지**는 위젯이 정한다. 위 코드에서 수강 행은 결제 버튼을 직접 가져오지 않는다.

카드가 직접 버튼을 가져오면 `entities → features`로 의존 방향이 뒤집힌다. React 요소를 전달하면 화면 안의 포함 관계와 코드의 의존 방향을 따로 설계할 수 있다.

## 4. 공개 API는 다른 코드에서 사용하도록 허용한 항목이다

여기서 API는 모듈의 사용 약속을 뜻한다. 서버에 보내는 `POST /enrollments`는 HTTP API다. 두 용어가 가리키는 경계를 구분하자.

| 사용하는 곳 | 가져오는 경로 | 이유 |
|---|---|---|
| 위젯에서 강좌의 마감 여부 확인 | `@/entities/course` | 슬라이스의 `index.ts`가 공개한 `isCourseFull` 사용 |
| 강좌 카드에서 같은 함수 사용 | `../model/course` | 같은 슬라이스 내부의 구현을 직접 참조 |
| 신청 버튼에서 공통 버튼 사용 | `@/shared/ui` | Shared의 세그먼트별 공개 API 사용 |

위젯이 `@/entities/course/model/course`를 직접 가져오면 내부 파일을 옮길 때 위젯까지 고쳐야 한다. 반대로 같은 슬라이스 내부에서 자기 `index.ts`를 다시 참조하면 순환 의존이 생길 수 있다. `features/enroll-course/index.ts`는 외부에 필요한 버튼만 내보내고 요청 함수와 훅은 내부에 둔다. [공개 API 공식 설명](https://feature-sliced.design/docs/reference/public-api)

## 5. 신청과 결제에서 데이터가 바뀌는 순서

이 LMS는 TanStack Query를 사용한다. 조회 방법을 엔티티에 모으고 행동에 따른 후처리를 기능에 두는 것은 이 프로젝트의 설계 선택이다.

1. 강좌 목록이 `useQuery(courseQueries.list())`로 조회한다. 캐시 키는 `["courses", "list"]`다.
2. 신청 버튼을 누르면 `useEnrollCourse`가 `POST /enrollments`를 보낸다. 정원이 찼다면 서버의 409 응답에 담긴 이유를 표시한다.
3. 신청에 성공하면 `courseQueries.all()`과 `enrollmentQueries.all()`을 사용해 관련 캐시를 무효화한다. `["courses"]`로 시작하는 목록 키도 대상이다. 현재 사용 중인 쿼리는 기본적으로 다시 조회하고, 비활성 쿼리는 오래된 상태로 표시된다. [캐시 무효화 동작](https://tanstack.com/query/latest/docs/framework/react/guides/query-invalidation)
4. 내 수강에서 `POST /payments`의 HTTP 202 응답을 받으면 결제 번호가 생긴다. 아직 결제 결과는 모른다. `usePayEnrollment`가 `GET /payments/{paymentId}`로 확인한다.
5. 결제가 진행 중일 때만 1초 간격으로 조회한다. 조회 자체가 실패하면 반복을 멈추고 같은 번호로 결과를 다시 조회할 수 있다. 결제 요청을 새로 보내지 않는다.

| 결제 상태 | 수강 상태 | 남은 자리 |
|---|---|---|
| `STARTED` 진행 중 | 아직 `APPLIED` 신청 | 신청할 때 한 자리 차감 |
| `COMPLETED` 완료 | `APPROVED` 승인 | 그대로 유지 |
| `FAILED` 실패 | `REJECTED` 거부 | 한 자리 반환 |

결제 결과를 수강 관리가 이벤트로 받아 처리하므로 두 상태가 잠시 다를 수 있다. 예제는 결제 종료 0.3초 뒤에 한 번 캐시를 무효화한다. 이 시간 안에 반영된다는 보장은 없다. 갱신이 늦으면 내 수강을 다시 열어 확인한다.

## 6. 새 코드의 위치를 정하는 기준

[FSD 2.1의 Pages First](https://feature-sliced.design/docs/guides/migration/from-v2-0)는 페이지에서 출발한다. 한 화면에서만 쓰는 설명과 상태는 그 페이지에 두어도 좋다. 여러 화면에서 같은 업무를 공유하게 되면 어떤 책임을 함께 옮길지 판단한다.

| 바뀌는 요구 | 먼저 살펴볼 위치 | 판단 근거 |
|---|---|---|
| 강좌 목록의 안내 문구 변경 | `_pages/courses/ui` | 이 페이지의 맥락에만 필요하다. |
| 강좌 마감 표시 기준 변경 | `entities/course/model` | 강좌 카드와 버튼에 같은 판단이 필요하다. |
| 신청 성공 후 갱신할 데이터 변경 | `features/enroll-course/model` | 신청 행동의 후처리다. |
| 카드 아래 어떤 버튼을 넣을지 변경 | `widgets/course-catalog/ui` | 카드와 행동을 함께 아는 곳이다. |
| 모든 기본 버튼의 모서리 모양 변경 | `shared/ui` | 업무 지식 없이 바꿀 수 있다. |

이 작은 LMS에서는 각 역할을 비교할 수 있도록 한 화면에서만 쓰는 위젯과 기능도 분리했다. 그래서 Steiger의 `fsd/insignificant-slice` 검사를 꺼 두었다. 모든 프로젝트에 여섯 레이어를 만들거나 사용 횟수가 두 번이 되면 무조건 분리할 필요는 없다.

백엔드의 이벤트 스토밍 보드는 업무 용어를 맞추는 데 도움이 된다. 예를 들어 프론트의 `Course`는 백엔드가 목록에 제공하는 `CourseView`의 모양이다. 정원을 잠그고 검증하는 책임은 백엔드에 남는다. 애그리거트나 커맨드 수로 프론트의 슬라이스 개수를 결정하지 않는다.

## 실행 환경과 검사 범위

Node.js 24를 권장한다. Steiger 0.11은 Node.js 22.18 이상이 필요하다. 백엔드 완성본을 8080 포트에서 실행한 뒤 `lms-fsd` 폴더에서 `npm ci`, `npm run dev` 순으로 실행한다. [강좌 목록](http://localhost:3000/courses)과 [내 수강](http://localhost:3000/my/enrollments)을 볼 수 있다. 브라우저는 `/api/courses`를 호출하고 Next.js가 백엔드의 `/courses`로 전달한다.

`npm run fsd`는 `src/` 안의 구조와 import를 검사한다. 루트 `app/`의 연결, UI 동작, 업무상 적절한 분리까지 판단해 주지는 않는다. 타입은 `npm run typecheck`, 코드 규칙은 `npm run lint`, Next.js 빌드는 `npm run build`로 확인한다.

| Steiger 메시지 | 의미 | 이 예제에서의 해결 방법 |
|---|---|---|
| Forbidden import from higher layer | 위 레이어를 참조했다. | 위젯에서 버튼을 만들어 카드에 넘긴다. |
| Forbidden cross-import | 같은 레이어의 다른 슬라이스를 직접 참조했다. | 둘을 함께 쓰는 상위 슬라이스에서 조합한다. |
| Forbidden sidestep of public API | 내부 파일 경로를 직접 참조했다. | 필요한 항목을 공개하고 슬라이스의 진입점에서 가져온다. |
