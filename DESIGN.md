# DESIGN.md — 예린님의 학습 노트 디자인 시스템

이 문서는 블로그의 **모든 시각 규칙의 기준**이다. 사람이든 AI Agent(Claude Code)든, 화면·페이지·글의 스타일을 만들거나 고칠 때는 이 문서를 먼저 읽고 따른다.

- 값(색·글꼴·간격): `assets/css/tokens.css`
- 컴포넌트 스타일: `assets/css/site.css`
- 연결부: `_includes/head/custom.html` (위 두 파일을 불러오기만 함)
- 작업 방법: 디자인을 바꿀 때는 `/design` 스킬로 작업하고, 커밋 전에 `design-guard` 에이전트로 검사한다.

---

## 1. 콘셉트: Terminal Log

174일 부트캠프를 **터미널에 남기는 작업 로그**로 표현한다. 개발자가 매일 보는 화면(터미널, GitHub)의 문법을 빌려서, 꾸밈 없이 정보가 바로 읽히게 한다.

- 배경은 터미널 먹색(다크) / 흰색(라이트), 포인트는 **에메랄드**(`--c-signal`) 하나. 카테고리는 시안(Cloud)·마젠타(Database)·앰버(Projects).
- UI(제목·메뉴·라벨·숫자·날짜)는 **고정폭 글꼴**(`--font-ui`), 게시글 본문은 읽기 편한 **Pretendard**(`--font-sans`).
- 터미널 문법을 표현 수단으로 쓴다: `$ 명령` 프롬프트, `## 제목` 기호, `[1/3]` `[done]` 대괄호, `./cloud` 경로, `ls -l` 목록, 깜빡이는 커서.

### 디자인 원칙 (우선순위 순)

1. **한눈에 들어온다.** 목록은 "날짜 | 제목 + 한 줄" 행 구조. 카드 격자는 정말 필요한 곳(달력, 자료, 홈 대시보드)에만. 홈은 넓은 화면에서 **한 화면에 한 덩어리**(`.home-ch`)만 보이게 여백을 넉넉히 두고, 테두리 상자는 최소로(대시보드 progress·잔디 정도) 줄인다.
2. **읽기 편하다.** 본문 17~18px, 줄간격 1.8. 긴 한글 본문에는 고정폭 글꼴을 쓰지 않는다. 게시글은 왼쪽 프로필 없이 화면 폭을 채우고(한 줄 길이 제한 없음) 오른쪽 목차만 남긴다.
3. **AI가 만든 티를 내지 않는다.** 아래는 쓰지 않는다.
   - UI 속 이모지 아이콘(동그란 배경에 넣은 ☁️🚀 등). 이모지는 게시글 콜아웃 표시(💡🔴🟢⚠️🚨)에만.
   - 빛 번짐(glow, radial-gradient 배경), 그라데이션 글자
   - 알약 모양(999px) 칩·버튼. 모서리는 최대 6px.
   - 박스 안에 박스를 겹겹이. 구분은 선(`--c-line`)과 면 색 차이로.
4. **색은 정보다.** 카테고리 색 3개, 상태 색 4개 외에 새 색을 만들지 않는다.
5. **말투는 담백하게.** UI 라벨은 짧은 명령어·영문 소문자(`done`, `running`, `copy link`, `cd ~/cloud`) 또는 짧은 한국어. 감탄사·이모지 문구는 쓰지 않는다.

---

## 2. 토큰

모든 값은 `tokens.css`의 CSS 변수로만 쓴다. **`site.css`와 페이지 파일에 `#hex`, `rgb()`를 직접 쓰지 않는다.**

### 2.1 색

| 토큰 | 값 | 용도 |
|---|---|---|
| `--c-bg` | `#0D1117` | 페이지 배경 |
| `--c-surface` | `#10151C` | 패널·카드·터미널 창 |
| `--c-surface-2` | `#161B22` | hover, 표 머리, 창 제목줄 |
| `--c-code-bg` | `#0A0E14` | 코드 블록 |
| `--c-line` | `#21262D` | 기본 구분선 |
| `--c-line-strong` | `#30363D` | 버튼·칩 테두리 |
| `--c-text` | `#E6EDF3` | 본문, 제목 |
| `--c-text-2` | `#B4BEC8` | 보조 설명, 요약 |
| `--c-text-3` | `#8B949E` | 날짜, 캡션, 기호(`##`, `[ ]`) |
| `--c-signal` | `#10B981` | **메인 포인트(에메랄드)**: `$`, 링크, 활성, 진행 막대, 포커스 |

**카테고리 색** — 상단 탭 점, 섹션 머리, 카드 윗선(`.res-card`), 카테고리 배지(`.cat-label--tint`), 홈 둘러보기(`.folder__name` 고른 폴더 이름, `cd ~/…` 링크, `.split__art` 선 그림 포인트, 고른 탭의 3px 막대 — 지금 고른 폴더를 알려준다)에만 쓴다. 모두 어느 섹션인지 알려주는 정보다. 넓은 면에는 단색 반투명 틴트(`color-mix(in srgb, var(--cat) 12%, transparent)`)만 깐다 — 그라데이션이 아니다.

| 토큰 | 값 | 카테고리 |
|---|---|---|
| `--c-cloud` | `#79C0FF` | Cloud (시안) |
| `--c-database` | `#F778BA` | Database (마젠타) |
| `--c-projects` | `#E3B341` | Projects (앰버) |

**상태 색** — 콜아웃 박스에만 쓴다.

| 토큰 | 값 | 콜아웃 |
|---|---|---|
| `--c-info` | `#79C0FF` | 💡 요약 |
| `--c-danger` | `#FF7B72` | 🔴 에러 |
| `--c-success` | `#7EE787` | 🟢 해결 |
| `--c-warning` | `#E3B341` | ⚠️ 🚨 주의 |

### 2.1-1 라이트 테마 값

상단바 해·달 버튼으로 모든 페이지에서 바꿀 수 있다. 선택은 브라우저에 저장되고, 고른 적이 없으면 기기 설정(다크/라이트)을 따른다.

| 토큰 | 다크 | 라이트 |
|---|---|---|
| `--c-bg` | `#0D1117` | `#FFFFFF` |
| `--c-surface` / `--c-surface-2` | `#10151C` / `#161B22` | `#F6F8FA` / `#EAEEF2` |
| `--c-line` / `--c-line-strong` | `#21262D` / `#30363D` | `#D8DEE4` / `#C3CBD3` |
| `--c-text` / `-2` / `-3` | `#E6EDF3` / `#B4BEC8` / `#8B949E` | `#1F2328` / `#3D444D` / `#57606A` |
| `--c-signal` | `#10B981` | `#0F766E` (흰 배경 대비 5.5:1. `#0D9488`은 3.7:1이라 글자에 못 쓴다) |
| `--c-cloud` / `--c-database` / `--c-projects` | `#79C0FF` / `#F778BA` / `#E3B341` | `#0969DA` / `#BF3989` / `#9A6700` |
| `--c-danger` / `--c-success` / `--c-warning` | `#FF7B72` / `#7EE787` / `#E3B341` | `#CF222E` / `#1A7F37` / `#9A6700` |
| `--c-code-*` (코드 블록) | 두 테마 공통으로 어두움 | ← 같음 |

라이트 값은 흰 배경에서 **글자로 읽히도록(대비 4.5:1 이상)** 한 단계 진하다. 새 색 토큰은 반드시 두 블록에 모두 넣는다.

테마를 바꾸면 함께 바뀌는 것(`_includes/footer/custom.html`):
- `data-src-light` 속성이 있는 이미지(GitHub Streak, 기술 스택 아이콘)는 라이트용 주소로 교체
- 댓글(utterances)은 `github-light` / `github-dark`로 전환
- 방명록(giscus)은 `giscus-light.css` / `giscus-dark.css`(`/guestbook/`은 `giscus-board-*.css`)로 전환
- Mermaid 다이어그램은 새 토큰 색으로 다시 그림
- 기여 캘린더(ghchart)는 다크에서만 색 반전 필터
- 전환은 누른 자리에서 퍼지는 원형 와이프(2.4). View Transitions 미지원 브라우저에서만 0.3초 색 전환(`.theme-anim`)을 폴백으로 쓰고, 모션 줄임 환경은 즉시 바뀐다

### 2.2 글꼴

| 토큰 | 글꼴 | 용도 |
|---|---|---|
| `--font-sans` | Pretendard Variable | 게시글 본문, 긴 설명 |
| `--font-ui` | JetBrains Mono (한글은 Pretendard로 대체) | 제목·메뉴·라벨·숫자·날짜·버튼 |
| `--font-mono` | JetBrains Mono | 코드 |

고정폭은 인터페이스에만 쓴다. JetBrains Mono에는 한글이 없어서 한글은 자동으로 Pretendard로 나온다(의도한 조합). 위계는 크기와 굵기로만 만든다.

`1rem`은 모바일 16px, 1024px 이상 17px이다. 아래 크기는 이 기준으로 변한다.

| 토큰 | 크기 | 쓰는 곳 |
|---|---|---|
| `--fs-3xl` | 48px | 홈의 "N일차" 숫자 (한 곳뿐) |
| `--fs-2xl` | 36px | 페이지 제목 |
| `--fs-xl` | 28px | 본문 `##` |
| `--fs-lg` | 22px | 본문 `###`, 섹션 머리 |
| `--fs-md` | 19px | `####`, 카드 제목 |
| `--fs-base` | 17~18px | 본문 |
| `--fs-sm` | 16~17px | 요약, 메타, 버튼, 경로(breadcrumb) |
| `--fs-xs` | 14~15px | 캡션 |

규칙: 제목에 한 단어만 색칠하기, 영어 대문자 라벨(ALL CAPS), 제목 위의 장식용 작은 라벨은 쓰지 않는다.

### 2.3 간격 · 모서리 · 효과

- 간격은 4px 단위: `--s-1`(4) `--s-2`(8) `--s-3`(12) `--s-4`(16) `--s-5`(24) `--s-6`(32) `--s-7`(48) `--s-8`(64)
- 모서리는 **거의 각지게**: 칩·버튼 `--r-sm`(2), 카드·패널·표 `--r-md`(4), 터미널 창 `--r-lg`(6). `--r-pill`도 2px로 둔다(알약 모양 금지).
- 면 구분은 그림자가 아니라 **선(`--c-line`)과 면 색 차이**로 한다.
- `--glow`는 `none`이다. 빛 번짐으로 강조하지 않는다. "지금 여기"는 색·밑줄·`[running]` 같은 글자로 표시한다.
- 움직임은 2.4 모션 규칙을 따른다. 빛 번짐 없이 **위치·투명도·길이**만 움직인다.

### 2.4 모션

콘셉트는 **"로그가 찍힌다"**. 화면이 열리면 줄이 위에서 아래로 출력되고, 닿으면 프롬프트 `>`가 나온다. 화려함은 *타이밍과 순서*로 만들고, 장식(반짝임·번쩍임·떠다니는 도형)으로 만들지 않는다.

| 토큰 | 값 | 용도 |
|---|---|---|
| `--ease` | `cubic-bezier(.2,.7,.2,1)` | 모든 모션의 곡선 (빨리 가서 부드럽게 멈춤) |
| `--ease-spring` | `cubic-bezier(.34,1.56,.64,1)` | 살짝 넘쳤다 돌아오는 탄성. hover·누름의 `transform`에만 (카드, 요일 칸, 버튼, `↗` 화살표) |
| `--dur-fast` | .15s | 색·테두리 변화 |
| `--dur-mid` | .35s | hover 이동, 프롬프트 `>` 등장 |
| `--dur-reveal` | .55s | 스크롤 등장 |
| `--stagger` | 55ms | 목록 항목 간 시차 (`--i` × 이 값, 최대 8칸) |
| `--dur-slow` | 1.2s | 한 번의 재생 길이 상한 |

| 종류 | 어디에 | 동작 |
|---|---|---|
| 스크롤 등장 | 목록 행, 카드, 달력 칸, 스테이지, 타임라인, 통계 타일, 본문 `##` | 14px 아래에서 올라오며 나타남. 화면에 들어올 때 한 번만(Projects만 화면 밖으로 나갔다 다시 들어올 때마다 다시 재생). 태그(`/tags/`)·용어집(`/glossary/`) 목록은 등장 효과가 없다. 형제끼리 시차 |
| 대시보드 등장 | 홈 위쪽(통합 패널 `.dash` + progress) | 처음 열 때 두 칸이 `--i` × 90ms 시차로 떠오르고, `$ cat ~/README.md`는 `steps()`로 타이핑. 진행 막대·모듈 막대는 왼쪽에서 채워짐 |
| 마스크 리빌 | 홈 헤드라인 두 문장, 큰 일차 숫자(`.mask-up`) | 아래 경계선에서 위로 솟아오름: `translateY(100%)` + `clip-path: inset(0 0 100% 0)` → 제자리. 0.8초, 문장마다 120ms 시차(`--d`) |
| 점 격자 | 홈 README 칸 뒤(`canvas[data-dots]`) | 18px 간격 점. 마우스 반경 90px 안의 점만 `--c-signal`로 물들고 최대 2.4배로 커졌다가 천천히 돌아옴(빨리 들어오고 천천히 빠짐). 가라앉으면 그리기를 멈춘다. 모션 줄임이면 점만 찍힌다 |
| 슬라이딩 하이라이트 | 홈 최근 글 행, 둘러보기 패널 목록(`[data-glide]`) | `--c-surface-2` 판 하나가 마우스·포커스가 있는 행으로 `translateY`로 미끄러짐(높이는 1px 판을 `scaleY`). 목록에 처음 들어올 때는 그 자리에서 나타나고, 나가면 사라짐 |
| 패널 교체 | 홈 둘러보기(`[data-split]`) | 왼쪽 폴더 탭을 누르거나 마우스를 올리거나 방향키로 고르면 오른쪽 패널이 바뀜: 나가는 패널은 흐려지고, 들어오는 패널은 80ms 뒤 아래 12px에서 올라오며 나타남(`opacity` + `translateY`). 고른 탭의 왼쪽 3px 막대가 스프링으로 `scaleY` 0→1, 면 색은 0.35초 전환 |
| 선 그림 | 홈 둘러보기 아래 `.split__stage` > `.split__art` | 탭을 바꿀 때마다 큰 그림이 바뀌며 선이 0.9초 동안 그려지듯 나타남(`pathLength=1` + `stroke-dashoffset` 1→0, 0.12초 뒤 시작). 나갈 때는 바로 지움. 모션 줄임·JS 꺼짐에서는 처음부터 다 그려져 있다 |
| 타임라인 채움 | 홈 `.feed` | 화면 60% 선까지 내려온 비율만큼 채움 줄기가 `scaleY`(JS `--feed-p` 0~1)로 위에서 아래로 늘어나고, 그 선을 지난 노드 점이 `opacity`로 켜짐(0.35초). 스크롤을 따라가는 반응이라 1.2초 제한과 상관없다. 모션 줄임·JS 꺼짐이면 처음부터 다 채워진 상태 |
| 칸 상세 | 홈 modules · this-week 칸 | 마우스·포커스가 오면 본문(`.dash__body`)이 스프링으로 4px 뜨고 상세(`.dash__more`: 모듈 6개 이름, 이번 주 goal)가 아래 8px에서 올라옴. 마우스가 있는 1024px 이상에서만 숨겨 두고, 터치·좁은 화면은 처음부터 보임 |
| 상태 펄스 | 홈 `● 지금 상태` 점(`.bento__dot`) | 1px 링이 3.2배로 퍼지며 사라지기를 2초마다 반복 |
| 카운트업 | 홈 숫자(`[data-count]`: 일차·%·D-day·완료 모듈 수) | 0부터 제 값까지 0.9초(ease-out). 부팅 화면이 걷힌 뒤 시작. 모션 줄임이면 처음부터 제 값 |
| 카드 선 | 홈 `.bento__card` hover(통합 패널 제외) | 스프링으로 3px 뜨고, 위쪽 2px 선이 마우스가 들어온 자리(`--mx`)에서 양옆으로 그어짐(`scaleX`). 빛·그라데이션 대신 쓰는 "스포트라이트" |
| 섹션 등장 | 홈 아래 챕터(`.home-sec`: 최근 글·둘러보기·잔디) | 스크롤 등장과 같은 `reveal-up`을 챕터 덩어리째 한 번. 안의 카드·행은 따로 움직이지 않는다 |
| 제목 디코드 | 섹션 제목 | `01#$%&` 기호가 0.6초 동안 글자로 풀림. 페이지당 한 번 |
| 막대 | 모듈 진척 막대, 섹션 머리 색 선 | 왼쪽에서 차오름(`scaleX`) |
| 읽기 진행선 | 게시글(날짜 있는 글) 맨 위 2px | 스크롤에 맞춰 `--c-signal` 선이 늘어남 |
| hover | `.row` | 제목 앞에 `>`가 나오고 제목이 .5em 밀림 |
| hover | 카드(`.problem` `.proj-card` `.day` 등) | 2px 뜸 (그림자 대신 테두리 색). `.stage`만 1px |
| 누름 | 버튼·칩 | 스프링으로 hover 2px 뜨고, 누르면 1px 눌림 |
| hover | 요일 칸(`a.wdot`) | 스프링으로 3px 뜨며 1.06배 |
| hover | `↗` 화살표(`.arr`) | 링크에 마우스·포커스가 가면 오른쪽 위로 3px 톡 |
| 페이지 전환 | 모든 페이지 이동 | CSS View Transitions로 0.25초 겹쳐 바뀜. 상단바는 `view-transition-name`으로 고정. 미지원 브라우저는 평소처럼 이동 |
| 접기 | 홈 왼쪽 태그·기술 스택·용어집(`.home-side__fold`) | 펼치면 안의 내용이 `reveal-up`으로 한 번 올라옴 |
| 탭·필터 전환 | Cloud 모듈 스테이지, Database 섹션 칩 | 새로 보이는 영역이 `.swap-in`으로 한 번 올라옴 (`window.swapIn`) |
| last login | 홈 README 카드 아래 줄 | 지난 세션이 시작된 시각을 `localStorage`로 기억해 `last login: 2026-10-06 21:14 (3d ago)`를 타이핑. 첫 방문은 `first visit`, 저장소가 막힌 브라우저에서는 줄을 숨김 |
| 부팅 화면 | **세션 첫 페이지**에서만 약 1.2초 | 먹색 화면에 `$ tail -f learning-log` + `[ ok ]` 3줄이 찍히고 걷힘. 본문 애니메이션은 걷힐 때까지 멈춰 있음 |
| 테마 전환 | 해·달 버튼 | 누른 자리에서 새 테마가 원형(`clip-path: circle`)으로 0.55초 퍼짐. 미지원이면 0.3초 색 전환, 모션 줄임이면 즉시 바뀜. 전환 중 연타는 무시 |
| 검색 | 돋보기 | 열면 입력창 placeholder가 `$ grep -ri "검색어"`로 타이핑. 결과는 빈 화면→결과, 탭 전환 때만 시차 등장(글자를 칠 때마다 다시 재생하지 않음) |
| 목차 표시선 | 게시글 우측 목차 | 지금 읽는 항목 옆 2px 선이 `transform`으로 미끄러져 이동 |
| 상시 | 터미널 끝 커서 | 깜빡임 (무한 반복 둘 중 하나, 나머지 하나는 상태 펄스) |

규칙:
- **무한 반복은 커서와 홈 상태 펄스 둘뿐.** 나머지는 한 번 재생되고 끝나거나 마우스에 반응한다.
- 움직이는 속성은 `transform` `opacity` `clip-path`뿐이고, SVG 선 그림에 한해 `stroke-dashoffset`(레이아웃을 바꾸지 않는다)도 쓴다. `width`·`height`·`top` 등 레이아웃 속성은 애니메이션하지 않는다.
- 페이지를 열 때 처음부터 재생되는 종류는 **3가지 이하**(홈: ① 대시보드 등장 + 헤드라인·숫자 마스크 리빌(같은 첫 등장이라 한 종류로 센다) ② 명령·last login 타이핑 ③ 막대 채움 + 숫자 카운트업 — 같은 진행 값). 스크롤 등장은 화면에 들어올 때 따로 재생된다. 한 번의 재생은 1.2초를 넘기지 않는다. 상태 펄스는 등장이 아니라 상시 표시다.
- 새 색·그림자·그라데이션을 모션 때문에 추가하지 않는다.
- 부팅 화면은 `head/custom.html`이 `html.is-booting`을 먼저 붙여 깜빡임을 막는다. **2.2초(+페이드 0.3초 = 2.5초)가 지나면 무조건 걷고**, `prefers-reduced-motion`이거나 같은 세션의 두 번째 페이지부터는 아예 뜨지 않는다. 내용(글)을 가리는 시간을 늘리지 않는다 — 1.2초를 넘기지 않는다.
- 등장 효과는 JS가 `.will-reveal`을 붙일 때만 숨긴다. JS가 꺼졌거나 `prefers-reduced-motion: reduce`면 모든 것이 처음부터 보인다.
- 애니메이션 끝 상태를 `forwards`/`both`로 고정하지 않는다(hover의 `transform`을 덮어쓴다). 등장은 `backwards`.

---

## 3. 레이아웃

```
┌─────────────────────────────────────────────────────────┐
│ ◔ 예린님의 학습 노트                ● Cloud ● Database ● Projects │  상단바 (고정, 반투명)
├─────────────────────────────────────────────────────────┤
│ Home / Cloud / 20일차                              views │  경로 (게시글·섹션 페이지)
├──────────┬───────────────────────────────┬──────────────┤
│ 프로필    │ 본문 (게시글은 프로필 없이 전체 폭) │ 게시글 목차 │
│ (좌측)    │                               │ (게시글 목차만 sticky) │
└──────────┴───────────────────────────────┴──────────────┘
```

- 사이트 최대 폭 `--site-max-width`(1320px). 넓은 모니터에서 줄 길이가 끝없이 늘어나지 않게 한다.
- 모든 글자는 **왼쪽 정렬**. 가운데 정렬은 빈 상태 안내문(`.empty-note`)뿐.
- 1023px 이하에서는 1열. 홈 벤토는 2열, 640px 이하에서 1열.

### 3.1 정보 구조: "모듈"이 모든 것을 잇는다

부트캠프는 6개 모듈(`_data/modules.yml`)로 나뉘고, 세 섹션은 모두 **모듈 번호(`module:`)**로 연결된다.

```
모듈 N ──┬── Cloud     일차 학습노트 (type: daily)      → 주 단위 달력
         ├── Database  문제(yml) ← 풀이 글(type: practice) → 문제 카드 아래 단계 목록
         └── Projects  결과물 1개 + 연동기 시리즈         → 타임라인 정거장
```

| 페이지 | 구조 (위에서 아래로) |
|---|---|
| 홈 `index.md` | 오른쪽 패널이 없다. 네 덩어리(대시보드 · 최근 글 · 둘러보기 · 잔디)는 각각 `.home-ch` 챕터라, 1024px 이상에서는 한 화면 높이(`100svh - --fixed-offset`)를 채우고 내용이 세로 가운데에 놓인다. 1023px 이하는 높이를 늘리지 않고 챕터 사이 80px. 제목(`h1`)은 화면에 보이지 않게 둔다(`.visually-hidden`, 상단바 사이트 이름과 겹치므로). **대시보드**(`.bento--top`, 6열): 왼쪽 통합 패널 `.dash`(4칸, 바깥 틀 없이 안쪽 1px 선으로만 나눔: 위 README 전체 폭 — 점 격자 배경 + `$ cat ~/README.md` + 헤드라인 두 문장 + 상태 펄스·`last login` / 아래 modules · this-week 반반)와 오른쪽 **progress**(2칸, `--c-signal` 단색 면 + `--c-bg` 글자: 일차·elapsed·remaining 카운트업 + 진행 막대 + 시작·끝 날짜). 1023px 이하 1열이고 progress가 맨 위, 640px 이하에서는 패널 안 modules · this-week도 위아래로. 방문자 뱃지·방명록은 홈에 없다. 그 아래 `.home-sec` 세 덩어리는 `.feed` 세로 타임라인(왼쪽 1px 줄기 + `01` `02` `03` 머리·최근 글마다 노드 점)으로 이어진다: **최근에 쓴 글 3편**(`.row-list--recent` 행 목록: 날짜 · 제목 + 요약 한 줄 · 틴트 카테고리 배지, 슬라이딩 하이라이트) → **둘러보기**(`.split` 스플릿: 왼쪽 큰 폴더 이름 `~/cloud` `~/database` `~/projects` + 개수, 오른쪽 고른 폴더의 설명 · 최근 3개 · `cd ~/…` 링크, 그 아래 가로 전체에 고른 폴더의 큰 선 그림. 왼쪽은 탭 버튼이라 페이지 이동 없음. 1023px 이하는 탭이 위에 가로로) → **GitHub 잔디**(`.bento--gh`: streak 2칸 · contributions 4칸, 상자 없이 가운데 1px 세로선만, 1023px 이하 각각 전체 폭). 왼쪽 프로필은 화면을 따라다니되 안쪽 스크롤이 없다(패널이 화면보다 크면 JS가 `top`을 음수로 줘서 페이지를 내리는 동안 아래끝까지 보인다 — `footer/custom.html` "홈 왼쪽 프로필"). 프로필 아래에 **자주 쓴 태그**(최대 3줄, 누르면 `/tags/#태그`), **기술 스택** 아이콘(글 수 많은 순 최대 5개), **개념 용어집**(최근 글의 용어 최대 2줄 + 모두 보기) 바로가기 — `_includes/home-tags.html`. 세 덩어리는 처음엔 접혀 있고 제목줄 `[+]`로 펼친다. 1023px 이하는 1열이고, 이때 프로필 소개만 맨 위에 남고 태그·기술 스택·용어집은 본문 맨 뒤로 간다 |
| Cloud `cloud.md` | 섹션 머리 → **모듈 스테이지 6칸**(클릭 시 전환) → 모듈 제목 + **통계 타일 4개**(기간·학습노트는 중립, 문제풀이는 핑크·결과물은 라임 링크 타일) → (그 모듈에 `_data/lecture_sources.yml` 항목이 있으면) **원본 코드 목록** → **주 단위 달력** |
| Database `Database.md` | 섹션 머리 → **섹션 칩**(아티팩트 · 문제와 풀이 · 게임 순서, 항상 하나만 선택. 처음엔 아티팩트가 열리고 전체 보기·초기화 버튼은 없다. 같은 칩을 다시 눌러도 그대로이고, `/database/#problems`처럼 주소로 바로 열 수 있다) → 고른 섹션 하나. **문제와 풀이**는 **모듈 칩**(M1·M2 … 모듈이 생기면 저절로 늘어남. 하나만 선택, 같은 칩을 다시 누르면 해제) → 모듈별 `.group` 묶음 안에 문제 카드 + Lv 단계(`/database/#problems-m2`처럼 주소로 그 모듈만 열기). **아티팩트**도 모듈 칩(M1·M2 …) + 걸러 보기 입력줄 → 모듈 묶음 없이 접는 **시리즈 묶음 + 행 목록**(모듈은 시리즈 머리의 `M2` 글자). **게임** 등 `series`가 없는 자료는 카드 격자. 섹션 순서·톤·설명은 `_data/database_sections.yml`(이름이 `문제`인 항목이 문제와 풀이 자리), 거기 없는 분류는 기본 모양으로 맨 뒤 |
| Projects `Projects.md` | 섹션 머리 → **모듈 타임라인**. 완료 = 2열 카드(왼쪽 결과물 요약, 오른쪽 연동기 상세), 진행 중 = 안내, 시작 전 모듈은 맨 아래 **다음 정거장** 한 줄로 |
| 태그 `tags.md` (`/tags/`) | 머리 → 태그 글자 목록(2편 이상, 많이 쓴 순) + 1편짜리 접기 → 고른 태그(기본 가장 많이 쓴 태그) 하나의 `.group` + 얇은 `.row-list`. 상단 탭에는 없고 글 머리·홈의 태그 칩으로 들어온다 |
| 용어집 `glossary.md` (`/glossary/`) | 머리 → 걸러 보기 입력줄 → 모듈별 `.group` + `.row-list`. 상단 탭에는 없고 홈 왼쪽 프로필 아래의 "개념 용어집 · 모두 보기" 링크로 들어온다. 글의 개념 카드(`- **용어**` + 하위 목록)를 빌드 때 자동 수집: 첫 하위 항목이 설명, 행을 누르면 그 글로 이동 |
| 방명록 `guestbook.md` (`/guestbook/`) | 머리(`.page-intro`) → 2열(`.board`): 넓은 방명록(`.guestbook--wide`, 같은 giscus 스레드) + 오른쪽 안내·둘러보기(`.board-side`). 상단 메뉴 `./guestbook`(`_data/navigation.yml`)으로 들어온다 |
| 게시글 | 제목 → (선택) `#` 부제목 → 본문 → 이전/다음 → **관련 글**(같은 태그 최대 3편, 자동) → 댓글. 우측 목차(`##`부터) |

섹션 페이지(Cloud/Database/Projects)는 사이드바가 없으므로 본문이 사이트 폭 전체를 쓴다.

### 3.2 글 front matter 규칙 (디자인이 읽는 값)

| 글 종류 | 필수 | 선택 |
|---|---|---|
| Cloud 학습노트 | `categories: [Cloud]`, `type: daily`, `module: N`, `summary`, `excerpt` | `tags` (달력 칸에 앞 2개 표시). `summary`는 달력 칸 한 줄, `excerpt`는 목록·검색 요약 |
| Cloud 문제풀이 | `type: practice`, `module: N`, `topic`, `level_order` | 제목을 `Lv1 · 제목` 형식으로 쓰면 단계 라벨이 자동 분리됨 |
| Projects 결과물 | `categories: [Projects]`, `module: N` (type 없음) | `project_name`, `banner_emoji`, `live_url`, `repo_url`, `tags` |
| Projects 연동기 | `type: practice`, `module: N`, `topic`, `level_order` | `tags` (첫 번째가 칩으로 표시) |
| Cloud 원본 코드 (yml) | `dir`, `module`, `title`, `desc` (`_data/lecture_sources.yml`) | `dir`은 `C:\Lecture` 아래 폴더 이름이자 `assets/code/lecture/` 아래 폴더 이름. 파일은 `scripts/sync-lecture.ps1`로 텍스트 파일만 복사(이미지·jar 제외, 비밀번호 줄은 가림) |
| Database 문제 (yml) | `category: "문제"`, `title`, `url` | `module`, `topics: ["풀이 글의 topic"]` |
| Database 자료 (yml) | `category`, `title`, `url` 또는 `file` | `description`, `module`(적은 자료가 하나라도 있는 섹션은 모듈별 `.group` 묶음 + 맨 뒤 "모듈 없음", 하나도 없으면 묶음 없이 그리드 하나), `series`·`num`·`short`(섹션에 `series`가 하나라도 있으면 카드 격자 대신 시리즈 묶음 + 행 목록으로 나온다. 한 개짜리 자료는 모듈마다 맨 뒤 "단일 자료" 묶음에 모인다. 같은 `series`는 yml에 적은 순서대로, `num`은 번호, `short`는 묶음 안에서 보일 짧은 제목). 새 category는 `_data/database_sections.yml`에 `name`·`emoji`·`tone`·`desc` 한 줄 추가 |

---

## 4. 컴포넌트 카탈로그

새 화면을 만들 때 **아래 클래스를 조합**한다. 비슷한 것을 새로 만들기 전에 여기서 찾는다.

| 클래스 | 설명 |
|---|---|
| `.is-cloud` `.is-database` `.is-projects` | 요소에 붙이면 `--cat` 색이 정해진다. 아래 컴포넌트들이 이 색을 쓴다. |
| `.is-signal` | 카테고리가 아닌 페이지(태그·용어집·방명록)의 머리(`.page-intro`)에 붙이면 `--c-signal` 색을 쓴다. |
| `.cat-label` | `[cloud]` 형태의 카테고리 표시 |
| `.page-intro` (+ `__title` `__desc` `__stats`) | 섹션 페이지 머리. 밑줄 앞부분이 카테고리 색으로 빛남 |
| `.section-head` (+ `__aside`) | `## 제목` + 오른쪽 보조 정보(명령어·주석) |
| `.row-list` > `li` > `a.row` | **기본 목록.** `.row__date` `.row__main`(`.row__title` `.row__sub`) `.row__aside` |
| `.row--numbered` + `.row__num` | 순서가 있는 시리즈(1편, 2편…)에만 |
| `.group` (+ `__head` `__key` `__title` `__count`) | 모듈/주제/분류 묶음 머리. Database 문제와 풀이에서도 모듈 묶음에 쓴다(`data-mod`, 모듈 번호 1~6과 "모듈 없음"만 그려진다) |
| `.tabs` > `.tab.is-active` (+ `.tab__count`), `.tab-panel` | 탭 전환 |
| `.panel` | 선으로 구분된 어두운 면 |
| `.chip-list` > `.chip` | 태그, 키워드 (색 없음) |
| `.btn-line` / `.btn-solid` | 보조 버튼 / 주요 버튼 (화면당 주요 버튼 1개) |
| `.stages` > `.stage.is-done/.is-current/.is-upcoming` | Cloud 모듈 스테이지 (윗선이 진행 상태) |
| `.module-panel` (+ `__head` `__facts`) | 선택한 모듈의 요약 |
| `.week-grid` > `.week` > `.day` / `.day--off` / `.day--project` / `.day--empty` | 주 단위 달력 칸. `.day--project`는 `_data/project_periods.yml`의 기간에 든, 글 없는 평일 칸(초록 점선 + "프로젝트 기간"). 머리는 `.section-head`(`## 학습 달력` + `N주 · N편`). 그 모듈에서 가장 최근에 쓴 글의 칸에는 `.is-latest`가 붙어 테두리가 `--c-signal-line`이 되고 날짜 앞에 `latest · `가 보인다 |
| `.problem-list` > `.problem` (+ `.problem--unlinked`) | 문제 카드 |
| `.steps` > `.step` (+ `__lv` `__title`) | 풀이 단계 목록 |
| `.module-stats` > `.stat` / `.stat--link` / `.stat--muted` | 모듈 통계 타일. 링크 타일은 `is-섹션`색 |
| `.jump-nav` > `.jump[data-filter]` | Database 섹션 칩. 항상 하나가 `.is-active`이고(전체 보기 없음), 누르면 그 섹션(`[data-sec]`)만 보인다. `.jump-nav--sub` > `.jump[data-mod]`는 문제와 풀이 안의 모듈 칩(`M1`·`M2`, 하나만 선택, 같은 칩을 다시 누르면 해제, 숫자는 그 모듈의 문제 카드 수), `.jump[data-smod-chip]`는 아티팩트 안의 모듈 칩(같은 동작, 숫자는 자료 수). Cloud 모듈 통계 타일의 문제풀이 링크는 `#problems-m모듈번호`로 연결한다 |
| `.mbars` > `.mbar.is-done/.is-current/.is-upcoming` | 모듈 진척 막대(홈 모듈 카드 안, 링크 → `/projects/`). 진행 중 막대는 `_data/module_schedule.yml` 날짜 비율, 없으면 빗금 |
| `.section-head--idx` + `.sec-idx` | 홈 아래 챕터 머리. `01` `02` `03` 번호(`--c-signal`, 고정폭, `## ` 기호 대신) + 위쪽 1px `--c-line`으로 박스 없이 섹션을 나눈다 |
| `.src-links` · `.row.code-popup-trigger` | Cloud 모듈 패널의 "원본 코드" 목록(머리는 `.section-head`: `## 원본 코드` + 오른쪽 안내). `.row-list--compact`를 재사용하고, 행 전체가 코드 팝업을 여는 버튼이다(`code-popup.html`을 `trigger=false`로 불러 데이터만 내보내고, 버튼은 `class="row code-popup-trigger" data-dir="lecture/<폴더>"`로 직접 만든다). 새 컴포넌트를 만들지 않고 `.row`의 버튼 변형만 `site.css` "11. Cloud"에 둔다. 왼쪽 폴더 이름(`01_Git` 등, 11.5rem 칸, 640px 이하에서는 윗줄에 폴더 이름·수업 기간, 아랫줄에 제목) · 제목 · 오른쪽 `수업 기간 · N개 ▸`(예: `10.26 – 10.27 · 49개`). 설명은 행 위에 올리면 `title` 툴팁으로만 보인다. 수업 기간은 `scripts/sync-lecture.ps1`이 `_data/lecture_dates.yml`에 만든다(복사한 파일 수정일의 최소~최대, 손으로 고치지 않는다) |
| `.res-section` (+ `__head` `__title` `__desc` `__count`) | Database 자료 섹션 머리. `is-색이름`으로 톤 지정. 첫 섹션(`--first`)을 뺀 섹션은 위에 `--c-line` 구분선이 있어 섹션끼리 갈라 보인다(JS가 켜져 있으면 항상 한 섹션만 보여서 선은 쓰이지 않고, JS가 없어 섹션이 모두 펼쳐질 때 서로를 가르는 용도다). 다른 카테고리 탭의 색(Cloud 시안·Projects 앰버)은 톤으로 쓰지 않는다. 아티팩트는 `database` 톤 |
| `.res-grid` > `.res-card` | 자료 카드: 파비콘 + 도메인, 제목(카드 전체 클릭), 설명, 첨부파일 버튼. `series`가 없는 자료 섹션(게임 등)에서 쓴다 |
| `.series-list` > `.series` (+ `__head` `__name` `__mod` `__count`, `.series--loose`, `.series__head--static`) | 자료 시리즈 묶음. 자료에 `series`가 있는 섹션에서 쓴다(모듈 `.group` 없이 시리즈를 모듈 순서로 나열하고, 모듈은 머리의 `M2` 글자로만 표시). **폴더와 파일을 갈라 보이게 한다**: 2개 이상인 시리즈는 폴더로 보고 `<details class="series">`(`▸ 이름/ · M2 · N개`로 접힘, 이름 뒤에 `ls`처럼 `/`가 붙는다)로 먼저 나열한다. 머리(`__head`)는 `--c-surface` 면 색 띠 + `--fs-md` 굵게라서 행(`.row`)과 위계가 갈린다. 가장 최근 모듈의 시리즈만 `open`. 한 개짜리 자료는 모듈마다 맨 뒤에 **"단일 자료 M2 · N개" 한 묶음**(`.series--loose`, 접히지 않는 머리 `.series__head--static`, 화살표·`/` 없음)으로 모으고 행 오른쪽은 `open ↗`만 쓴다. 안에는 `.row-list.row-list--series` > `a.row`(번호 `.row__num` · 제목 + 설명 · `open ↗`)를 재사용한다. 번호는 원·상자 없이 글자로만 쓰고, 시리즈 안에 `num`이 하나라도 있으면 모든 행에 번호 칸을 둬서 제목 줄을 맞춘다(번호 없는 행은 흐린 `-`, `.row__num--none`). 폴더의 행 목록은 머리보다 `--s-4`(640px 이하 `--s-2`) 들여쓰고 단일 자료 묶음은 들여쓰지 않는다. Projects 타임라인·연동기와 겹치지 않도록 세로 색 선, 번호 원·상자, 앰버색을 쓰지 않는다. 카드를 쓰지 않는 이유: 20개 가까운 자료를 카드로 늘어놓으면 한 장씩 구분이 안 되고, `.row`는 제목과 설명을 한눈에 스캔하게 해 준다 |
| `.gloss-find[data-series-find]` | 시리즈가 있는 자료 섹션(아티팩트)의 걸러 보기 입력줄(`/glossary/`의 `.gloss-find` 재사용, 모듈 칩 `.jump[data-smod-chip]` 아래). 검색 범위는 제목·설명이고, 거르는 동안 맞는 시리즈는 펼치고 풀면 원래 접힘 상태로 돌아간다. 한 개짜리 자료는 맨 뒤 "단일 자료" 묶음에 모여 있고, 거르는 동안에는 줄마다 모듈을 본다(`li[data-smod]`). 동작은 `Database.md`의 인라인 스크립트 |
| `.proj-card--split` > `.proj-card__main` + `.proj-card__side` | 결과물 2열 카드 |
| `.chapter-list` > `.chapter` | 연동기 챕터 (번호 원 + 세로선) |
| `.next-stops` > `.next-stop` | 시작 전 모듈 모음 |
| `.week-strip` > `.wdot` | 홈 이번 주 기록 점(월~금). 글을 쓴 요일(`.is-on`)은 `<a class="wdot">`로 그날 학습노트에 연결되고(같은 날 글이 여럿이면 첫 글), 안 쓴 요일은 `<span>`. 링크는 hover 1px 뜸, 키보드 포커스 링 있음. 640px 이하에서는 터치하기 쉽게 점이 2.5rem으로 커진다. 점은 빌드 때 그려 두지만, 보는 사람의 오늘이 속한 주가 다르면 `footer/custom.html`의 "this week" 스크립트가 `.week-strip[data-week-posts]`(글 날짜→주소)·`[data-week-off]`(휴일)로 월~금을 다시 그린다 |
| `.chip--btn[data-search]` | 누르면 검색창이 열리며 그 단어로 검색 |
| `.sr-*` | 검색 결과 (탭, 그룹, 항목) |
| `.theme-toggle` | 상단바 라이트/다크 전환 버튼 (`_includes/masthead.html`) |
| `img[data-src-light]` | 라이트 테마에서 다른 주소로 바뀌는 외부 이미지 |
| `.timeline` > `.timeline__item.is-done/.is-current/.is-upcoming` | Projects 모듈 타임라인 |
| `.proj-series` | 결과물 카드 안 연동기 목록 |
| `.proj-slot` | 진행 중인 모듈의 빈 결과물 자리 |
| `.proj-card` | Projects 대표 카드 |
| `.project-hero` | 게시글 안 프로젝트 소개 박스 |
| `.term` (+ `__bar` `__path` `__now` `__body` `__cmd` `__cursor`) | 터미널 창. `/guestbook/`과 404에서 사용. `__now`(제목줄 오른쪽 상태 문구)는 글자를 보조색(`--c-text-2`)으로 쓰고 앞의 `●` 점만 `--c-signal`로 칠한다(점 하나로 상태를 알리고 글자는 차분하게 두려고). `.term__cmd`는 앞에 `$ `가 자동으로 붙는다 |
| `.pbar` (+ `__fill`) | 4px 얇은 진행 막대. `transform: scaleX`로 왼쪽에서 차오름 |
| `.bento` (+ `--top` `--gh`) > `.bento__card` | 홈 벤토 격자(6열 / 1023px 이하 1열)와 카드. 카드는 면 색 + 1px `--c-line` + `--r-lg`, 그림자·빛 없음. 위쪽 2px 선(`::before`, `--cat` 없으면 `--c-signal`)이 hover·포커스 때 `--mx` 자리에서 그어진다. 안쪽 글자: `__label`(`~/progress` 같은 고정폭 경로), `__cmd`(`.term__cmd`와 함께, `$ ` 자동), `__lead`, `__meta`, `__status` + `__dot`(펄스), `__big` > `__num` `__unit`, `__kv`, `__pbar`, `__ends`, `__note`. `--progress`는 `--c-signal` 면 + `--c-bg` 글자(다크 에메랄드 위 흰 글자는 2.5:1이라 쓰지 않는다; 다크는 먹색, 라이트는 흰색 글자). `.gh-card--streak` 2칸, `--chart` 4칸. 잔디(`.bento--gh`)는 카드 테두리·면·위쪽 선 없이 두 위젯 사이 1px `--c-line` 세로선 하나만(1023px 이하는 가로선), hover에 뜨지 않는다 |
| `.dash` > `.dash__cell` (+ `--readme` `--modules` `--week`, `__body`, `__more`) | 홈 통합 패널. 바깥 테두리·면 없이 안쪽 칸을 1px `--c-line`으로만 나눈다(박스 안 박스 금지). 패널 자체는 hover에 뜨지 않는다. README 칸에 `canvas.dots`. modules · this-week는 `__body`(늘 보임) + `__more`(hover·포커스 상세, 2.4 "칸 상세") |
| `.mask-up` | 아래 선에서 솟아오르는 등장(2.4). 감싼 글자를 `inline-block`으로 만든다. `--d`로 순서 |
| `[data-glide]` + `.glide` | 슬라이딩 하이라이트(2.4). 목록(`ul`)에 `data-glide`만 붙이면 JS가 판을 넣고 `.has-glide`를 붙여 행 자체의 hover 배경을 끈다 |
| `.cat-label--tint` | 카테고리 배지에 옅은 카테고리 색 면(12%). 홈 최근 글 |
| `.arr` | `↗` 링크 화살표. 링크 hover·포커스 때 오른쪽 위로 3px |
| `.split` (+ `__nav` `__item` `__idx` `__panes` `__pane` `__stage` `__art` `__more`) + `[data-split]` | 홈 둘러보기 스플릿 탭. 왼쪽 `__nav`는 `role="tablist"`, 폴더 이름 `__item`은 `<button role="tab">`(`aria-selected`, 고른 탭만 `tabindex=0`)이라 누르거나 마우스를 올리거나 ↑↓←→·Home·End 키로 패널만 바꾸고 **페이지는 이동하지 않는다** — 이동은 패널 아래 `__more`(`cd ~/cloud ↗`). 탭 한 줄은 `01` 번호(`__idx`) · 폴더 이름(`--fs-md`) · 개수, 고른 탭은 왼쪽 3px `--cat` 막대(`::before`, `scaleY` 스프링) + `--c-surface` 면. 패널(`role="tabpanel"`)은 한 칸에 겹쳐 두고 `.is-on`만 보인다. 스플릿 아래 `__stage`는 상자 없는 가로 전체 그림 자리(높이 9rem, 좁은 화면 8rem)로, 세 `__art`를 겹쳐 두고 고른 폴더 것만 보인다. 상자 없이 왼쪽 목록 오른편 선 하나로만 나눈다. 1023px 이하는 탭이 위에 가로로 놓이고(번호·막대 대신 고른 탭 밑줄 2px `--cat`) 패널은 하나만. 폴더 이름 좁은 화면 `--fs-sm`, 목록 글자 `--fs-base`. `__art`는 폴더마다 선 그림 SVG(viewBox 240×96을 키워 그리므로 `stroke-width` 1, 좁은 화면 1.1 — 화면에서 약 1.5px)(cloud: 서버·연결선, database: 테이블 스키마, projects: 브랜치 병합·배포): 바탕 `.art-base`는 `--c-text-3`(라이트에서 `--c-line-strong`은 너무 옅다), 포인트 `.art-cat`은 `--cat`, 원 안은 `--c-bg`. 장식이라 `aria-hidden`. 폴더 글자는 `.folder__name` `__count` `__desc` `__list` `__date` `__title`, `.is-cloud` 등으로 `--cat` |
| `.feed` + `.feed__fill` + `[data-feed]` | 홈 아래 세 챕터를 잇는 세로 타임라인. 왼쪽 1px 줄기(`::before`, `--c-line`) 위로 채움 줄기(`__fill`, `--c-signal`)가 스크롤만큼 내려온다. 섹션 머리(`.section-head--idx`)와 최근 글 행마다 9px 노드 점: 바탕 테두리 `--c-line-strong` + 면 `--c-bg`, 줄기가 지나가면(`.is-lit`) `--c-signal` 점이 켜진다. 왼쪽 여백 `--feed-pad`(`--s-6`, 1023px 이하 `--s-5`) |
| `.home-sec` | 홈 아래 섹션 묶음. 스크롤 등장이 덩어리째 한 번 걸리고, 안의 카드·행은 개별 등장에서 빠진다 |
| `.home-ch` (+ `--top`) | 홈 챕터. 1024px 이상 `min-height: calc(100svh - var(--fixed-offset))` + 세로 가운데 + 위아래 `--s-7`, 1023px 이하 높이 자동 + 위 80px |
| `.will-reveal` / `.is-in` | 스크롤 등장. JS가 붙이는 클래스라 직접 쓰지 않는다. `--i`로 시차 |
| `.swap-in` | 탭·필터로 새로 보이는 영역의 등장. `window.swapIn(el)`이 붙였다 뗀다 |
| `html.is-booting` / `.is-leaving` | 세션 첫 페이지 부팅 화면(의사 요소). `head/custom.html`이 붙이고 떼므로 직접 쓰지 않는다 |
| `.toc__marker` | 목차 활성 항목 표시선 (JS가 만듦, `nav.toc.has-marker`) |
| `html.theme-wipe` | 테마 전환 원형 와이프 중에만 붙는 클래스 (JS) |
| `.read-progress` | 게시글 맨 위 읽기 진행선 (JS가 만듦) |
| `.empty-note` | "아직 글이 없습니다" 안내 |
| `.code-popup-trigger` | "원본 코드 보기" 버튼. 게시글 안(`{% include code-popup.html dir="..." %}`, 글 하나에 1개)과 Cloud 모듈 패널의 `.src-links` 행(`.row.code-popup-trigger`)이 같은 팝업·JS를 쓴다 |
| `.code-popup` (+ `__win` `__actions` `__btn` `__list` `__row` `__body`) | 원본 코드 팝업. 터미널 창(`.term`) 재사용, 폴더→파일 트리를 `__list`/`__row`로 탐색하다가 파일을 고르면 `__body`(코드 블록 색)에 내용을 보여줌 |
| `.code-popup__tabs` > `.code-popup__tab` (+ `__note`, `__mark`) | 코드 팝업에서 `.java` 옆에 `X.out.txt`(실행 결과)가 있으면 나타나는 `코드 / 실행 결과` 탭. `.out.txt`는 목록에 안 나오고 `.java` 행에 `+ 실행 결과` 표시가 붙는다 |
| `.related-posts` | 글 하단 관련 글 묶음. 본문·목차가 float라 `clear: both`가 필요하다 (`.pagination`과 같은 이유) |
| `.home-side` (+ `__fold` `__head` `__tags` `__tags--terms` `__stack`) | 홈 왼쪽 프로필 아래 바로가기. 태그·기술 스택·용어집은 각각 `<details class="home-side__fold">`이고 `summary.home-side__head`가 제목줄이다(처음엔 접힘, 앞에 `[+]` / 펼치면 초록 `[-]`). summary 안에 링크를 넣지 않는다(버튼 안 링크). "모두 보기"(`.home-side__all`)는 펼친 내용 끝에 둔다. 태그는 글자만, 최대 3줄(`max-height: 5.4em`)에서 잘린다. `__tags--terms`는 개념 용어집 미리보기로(용어 앞에 `· `를 붙여 여러 단어 용어가 따로 읽히지 않게 한다), 가장 최근 글의 용어를 같은 글자 목록으로 보여주되 2줄(`max-height: 3.6em`)에서 잘리고 누르면 그 용어를 설명한 글로 간다(중복 용어는 한 번만). `__stack`은 `_data/skills.yml` 기준 글 수가 많은 기술 아이콘 최대 5개(skillicons 이미지, 1열에서는 `max-width: 17.5rem`). 1023px 이하에서는 `.sidebar`를 `display: contents`로 풀어 프로필 소개 → 본문 → `.home-side`(태그·기술 스택·용어집) 순서로 `order` 정렬한다(눈에 보이는 순서만 바뀌고 탭·읽기 순서는 DOM 순서인 프로필 → 태그 → 본문이다. 이 폭에서는 `display: contents`라 아래 "홈 왼쪽 프로필" sticky 계산은 의미가 없다). 태그·기술 스택·용어집 링크를 담은 `_includes/home-tags.html`을 `_includes/sidebar-custom.html`이 홈(`home_side: true`)에서만 불러온다 |
| `.tag-cloud` (+ `__n`) · `.tag-more` · `.row-list--compact` | `/tags/` 태그 목록(상자 없는 글자, 고른 태그는 `.is-active`로 `--c-signal` 밑줄), 1편짜리 태그를 접는 `<details>`, 제목 옆에 짧은 `summary`만 흐리게 붙인 얇은 글 줄(`.row-list--compact`). 고른 태그 하나의 `.group`만 보이는 동작은 `[data-tag-view]`(footer JS), JS가 꺼지면 전부 펼쳐진다. 글 머리의 링크 칩은 `a.chip`(테마 링크색을 덮어씀) |
| `.gloss-find` (+ `__prompt` `__input`) | `/glossary/` 걸러 보기 입력줄. `[data-gloss-find]`, `[data-gloss-item]`, `[data-gloss-group]` 속성을 `footer/custom.html`이 쓴다. 결과 개수는 `.jump-status`(`[data-gloss-status]`)에 표시 |
| `.guestbook` (+ `__hint` `__box` `__loading`) | 방명록. 터미널 창(`.term`)을 재사용하고 giscus 위젯이 들어온다(`_includes/guestbook.html`). 지금은 `/guestbook/`(`wide=true`)에서만 쓴다. 위젯은 화면에 가까워질 때 불러온다. 반응(이모지)은 끈다. giscus iframe 안의 모양은 사이트 CSS가 닿지 않아서 `assets/css/giscus-dark.css`·`giscus-light.css`(giscus 기본 테마 + 모양만 더함)로 정한다: 입력창은 2줄 높이로 고정, 댓글 목록(`.gsc-timeline`)은 `max-height: 16rem`에서 안쪽 스크롤 |
| `.guestbook--wide` · `.guestbook__more` | `/guestbook/` 전체 보기 방명록(`include guestbook.html wide=true`). 위젯 최소 높이 12rem. 바깥 `.board` 2열 격자(방명록 : `.board-side` = 1.6 : 1, 오른쪽 칸 최소 16rem, 1023px 이하 1열)의 왼쪽 칸이고, 오른쪽 `.board-side`는 안내(`.panel`) + 둘러보기(`.row-list`). giscus 테마는 댓글 목록 스크롤 제한이 없는 `assets/css/giscus-board-dark.css`·`giscus-board-light.css`(입력창 3줄)를 쓴다. `__more`는 좁은 방명록(wide 없이 include)의 전체 보기 링크 — 지금은 쓰는 곳 없음 |
| `.toc__toggle` · `nav.toc.has-toggle` / `.is-open` | 게시글 목차 접기. 1023px 이하(1열)에서만 쓴다: 목차를 본문 위에 펼치지 않고, 경로(breadcrumb) 줄 아래 오른쪽의 `[ 목차 보기 ]` 버튼(연한 면 색 `--c-surface` + 테두리)으로 접어 둔다. 누르면 버튼 아래로 패널(`.toc__menu`, `min(22rem, 100vw - 2 * --s-4)`)이 열리고, 항목 선택·바깥 클릭·Esc로 닫힌다. 1024px 이상은 기존 오른쪽 고정 목차. 버튼은 JS(`footer/custom.html` "목차 접기")가 만들고 `.page__inner-wrap`에 `.has-toc-toggle`을 붙인다. 위치·접힘 규칙은 모두 이 클래스 아래에 있어서(`:has()` 미사용) JS가 꺼지면 목차가 본문 위에 그대로 펼쳐진다. 패널은 본문 위에 뜨므로 `--shadow-pop`을 쓴다. 키보드: `aria-expanded`·`aria-controls`, Esc로 닫으면 포커스가 버튼으로 돌아오고 Tab으로 밖으로 나가도 닫힌다. 640px 이하에서 버튼 높이 2.5rem |
| `.code-popup__body.highlight` | 원본 코드 팝업의 문법 색. 파일 확장자(java·sql·gradle·css·html·jsp·xml·properties·yaml·md)에 따라 JS가 게시글 코드(Rouge)와 같은 클래스(`k` `s` `c1` `nf` 등)로 색을 입히고, 색 값은 테마가 정한 것을 그대로 쓴다. `.out.txt`(실행 결과)는 색 없이 보여준다 |

### 4.1 게시글 안에서 자동으로 적용되는 것 (`_includes/footer/custom.html`)

| 작성 방법 | 결과 |
|---|---|
| 문단/목록 맨 앞에 💡 🔴 🟢 ⚠️ 🚨 | 상태 색 콜아웃 박스 |
| `- **용어**` + 하위 목록 | 개념 카드 (위 구분선 + 용어 강조) |
| 15줄 넘는 코드 블록 | 접기/펼치기 |
| 모든 코드 블록 | 복사 버튼 |
| 본문 이미지 클릭 | 화면 전체로 확대 보기. 확대 화면에서 이미지를 다시 누르면 실제 크기로 토글, 바깥을 누르거나 `[esc] 닫기`·Esc 키로 닫힘 |
| 표 | 가로 스크롤 틀로 감싸짐 |
| 글 안의 `#` 부제목 | 목차에서 제외 (`_includes/toc.html`이 `##`부터 목차로 만듦) |
| 코드 블록 언어 (```bash) | 오른쪽 위 언어 라벨 |
| 글 front matter | 제목 아래 정보줄: 모듈 · 날짜 · 읽는 시간 · 태그(누르면 `/tags/#태그`) — `_includes/page__meta.html` |
| `type: practice` + `topic` | 시리즈 진행 표시: "N편 중 M번째" + 단계 칸, 문제풀이는 "문제 보기" 링크 |
| 긴 글 | 한 화면 넘게 내리면 오른쪽 아래 맨 위로 버튼 |
| ` ```mermaid ` | 토큰 색으로 그려진 다이어그램 |
| `{% include code-popup.html dir="..." %}` | "원본 코드 보기" 버튼. 누르면 `assets/code/<dir>/` 전체를 폴더→파일 트리로 보여주고, 파일을 고르면 fetch해서 터미널 창 팝업에 표시(뒤로가기·복사 포함). `X.java` 옆에 `X.out.txt`(한 번 실행한 결과)가 있으면 `코드 / 실행 결과` 탭이 생기고, `.out.txt`는 목록에서 숨는다 |
| 글 하단 (이전/다음 글 아래) | `_includes/related_posts.html`: 겹치는 태그가 많은 글 최대 3편(`_data/tag_rules.yml`의 분류성 태그는 점수에서 제외). 겹치는 태그가 없으면 그리지 않는다 |

---

### 4.2 검색

검색 데이터는 **돋보기를 처음 누를 때만** 불러온다(`_includes/search/lunr-search-scripts.html`). 다른 페이지 로딩에는 영향이 없다.

상단 돋보기를 누르면 본문 자리에 검색 화면이 열린다. 테마 기본 lunr 대신 `assets/js/lunr/lunr-en.js`의 부분 문자열 검색을 쓴다(한글 단어 중간 일치).

- 데이터: `assets/js/lunr/lunr-store.js`가 모든 글 + `database_links.yml` 자료를 모은다.
- 분류: Cloud 학습노트 → **Cloud**, 문제풀이·문제·자료 → **Database**, 결과물·연동기 → **Projects**.
- 결과 화면: **전체 / Cloud / Database / Projects** 탭(개수 표시). 전체 탭은 섹션별로 3개씩 보여주고 "모두 보기"로 해당 탭 이동.
- 점수: 제목 > 태그 > 요약 > 본문. 여러 단어는 모두 포함된 글만(AND). Enter는 첫 결과로 이동, Esc는 닫기.
- 어느 페이지든 `data-search="단어"` 속성을 가진 버튼은 검색 트리거가 된다.

## 5. 글 작성 규칙 (스타일 관련)

- **게시글 `.md`에 `<style>`을 넣지 않는다.** 글자 크기 조절(`.page__content { font-size: ... }`)도 금지 — 모든 글이 같은 크기로 읽혀야 한다.
- 인라인 `style="color: ..."` 금지. 필요한 표현이 있으면 `site.css`에 컴포넌트를 추가하고 이 문서 4장에 한 줄 기록한다.
- 제목(`##`, `###`)에 이모지를 넣지 않는다. 이모지는 콜아웃 표시용으로만 쓴다.
- Projects 글 front matter: `banner_emoji`(카드 아이콘), `live_url`(라이브 버튼), `repo_url`(GitHub 버튼, 라이브 주소가 없으면 강조 버튼), `tags`(칩)를 쓴다. `banner_gradient`는 더 이상 쓰지 않는다.

---

## 6. 외부 위젯 예외

외부 이미지 서비스는 CSS 변수를 못 읽기 때문에 **URL에 색을 직접 넣는 것만 예외로 허용**한다. 토큰을 바꿨다면 이곳도 같이 바꾼다.

| 위젯 | 파일 | 색 파라미터 |
|---|---|---|
| 조회수 뱃지 | `_includes/footer/custom.html` | `left_color=161B22` `right_color=0F766E` (흰 글자라 라이트 포인트 색) |
| GitHub Streak | `index.md` | `ring` `currStreakLabel` = signal, `fire` = projects 앰버, `currStreakNum` `sideNums` = text, `sideLabels` = text-2, `dates` = text-3 |
| 기여 캘린더 (ghchart) | `index.md` | `0F766E`(라이트 signal) — 라이트는 그대로, 다크는 CSS 필터로 반전 |
| 댓글 (utterances) | `_config.yml` | `theme: "github-dark"` (라이트에서는 스크립트가 `github-light`로 전환) |
| 방명록 (giscus) | `_config.yml` `giscus`, `_includes/guestbook.html` | `data-theme`: 다크 `assets/css/giscus-dark.css` / 라이트 `giscus-light.css`의 절대 주소(테마 전환 시 `themechange` 이벤트로 iframe에 전달). `/guestbook/`은 댓글 목록 스크롤 제한이 없는 `giscus-board-dark.css`·`giscus-board-light.css`를 쓴다. 두 파일은 색을 바꾸지 않고 giscus 기본 테마를 `@import`한 뒤 모양만 더한다. giscus는 https로 공개된 CSS만 불러오므로 로컬 미리보기(`jekyll serve`)에서는 이 모양이 적용되지 않을 수 있고, 배포된 주소에서 두 테마를 눈으로 확인한다. `category_id`가 비어 있으면 "준비 중" 안내만 보인다 |
| 라이트 테마 위젯 | `index.md`, `_includes/home-tags.html` | 각 `<img>`의 `data-src-light` (Streak: 라이트 토큰 색, skillicons: `theme=light`) |
| 브라우저 테마색 | `_includes/head/custom.html` | `theme-color` = `--c-bg` |

---

## 7. 한 번에 분위기를 바꾸는 방법

1. `assets/css/tokens.css`의 값만 바꾼다. (예: `--c-signal`을 다른 색으로) — 다크 블록과 라이트 블록을 **둘 다**
2. 6장 외부 위젯 표의 색을 맞춘다.
3. 끝. `site.css`와 페이지 파일은 건드리지 않아도 전체에 반영된다.

---

## 8. 변경 전 체크리스트

- [ ] 새로 쓴 색이 모두 `var(--...)`인가? (`site.css`에서 `#`로 검색했을 때 결과가 없어야 함)
- [ ] 새 색 토큰에 다크·라이트 **두 값**이 있는가? 두 테마에서 모두 눈으로 확인했는가?
- [ ] 외부 이미지를 추가했다면 `data-src-light`를 넣었는가?
- [ ] 목록을 카드 대신 `.row`로 만들 수 있는지 먼저 검토했는가?
- [ ] 390px 폭(모바일)에서 가로 스크롤이 생기지 않는가?
- [ ] 키보드 Tab으로 이동할 때 포커스 링이 보이는가?
- [ ] 새 모션이 2.4 규칙(transform·opacity·clip-path만(SVG 선은 stroke-dashoffset), 한 번 재생, 1.2초 이내, 무한 반복은 커서와 홈 상태 펄스 둘뿐)을 지키는가?
- [ ] `prefers-reduced-motion: reduce`에서 내용이 모두 보이는가? (`.will-reveal`이 숨긴 채 남지 않는가)
- [ ] 부팅 화면이 2.5초 안에 걷히는가? 같은 세션 두 번째 페이지에서 안 뜨는가?
- [ ] hover `transform`이 `animation` 고정(`forwards`/`both`)에 덮이지 않는가?
