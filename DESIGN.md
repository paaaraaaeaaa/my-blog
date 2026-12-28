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
- 제목과 한글 문장은 **Pretendard**(`--font-sans`), **고정폭 글꼴**(`--font-ui`)은 날짜·숫자·태그·메뉴·명령·코드에만 쓴다. 고정폭은 띄어쓰기가 넓어 한글 제목이 벌어져 보인다.
- 터미널 문법은 **한 화면에 한두 군데만** 쓴다: 페이지 맨 위 `$ 명령` 한 줄, 상단바 `./cloud`, 모듈 상태 `[done]`, 깜빡이는 커서. 제목 앞 `##`·`###`, 반복되는 대괄호는 붙이지 않는다. 글이 먼저 보여야 한다.

### 디자인 원칙 (우선순위 순)

1. **한눈에 들어온다.** 목록은 "날짜 | 제목 + 한 줄" 행 구조. 홈과 Cloud·Database·Projects는 상자 대신 섹션 머리와 1px 선으로 나누고, 홈은 1024px 이상에서 한 화면에 한 섹션만 보인다(`.home-sec`).
2. **읽기 편하다.** 본문 17~18px, 줄간격 1.8. 긴 한글 본문에는 고정폭 글꼴을 쓰지 않는다. 게시글은 왼쪽 프로필 없이 본문 한 줄을 `--measure`(48rem, 한글 약 44자) 안에 두고, 오른쪽 목차만 남긴다.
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
| `--c-code-signal` | `#10B981` | 코드 면 위의 강조 글자(코드 팝업의 폴더 이름). 두 테마 공통 |
| `--c-line` | `#21262D` | 기본 구분선 |
| `--c-line-strong` | `#30363D` | 버튼·칩 테두리 |
| `--c-text` | `#E6EDF3` | 본문, 제목 |
| `--c-text-2` | `#B4BEC8` | 보조 설명, 요약 |
| `--c-text-3` | `#8B949E` | 날짜, 캡션 |
| `--c-signal` | `#10B981` | **메인 포인트(에메랄드)**: `$`, 링크, 활성, 진행 막대, 포커스 |

**카테고리 색** — 상단 탭 점, 섹션 머리, 세 폴더 페이지에서 고른 목록 막대(`.browse .split__item`), 모듈 글자 탭 밑줄(`.jump`), 세 폴더 페이지의 선 그림과 링크·이름 글자(`.browse__facts a` `.work`의 hover `.problem__open` `.step:hover` `.row__file`), 카테고리 표시(`.cat-label`), 홈 기록 고리 윗선·이름(`.loop__node` `.loop__key`), 홈 아카이브(`.folder__name` 고른 폴더 이름, `전체 보기` 링크, `.split__art` 선 그림 포인트, 고른 탭의 3px 막대 — 지금 고른 폴더를 알려준다)에만 쓴다. 모두 어느 섹션인지 알려주는 정보다.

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
- `data-src-light` 속성이 있는 이미지(기술 스택 아이콘)는 라이트용 주소로 교체
- 댓글(utterances)은 `github-light` / `github-dark`로 전환
- 방명록(giscus)은 `giscus-light.css` / `giscus-dark.css`(`/guestbook/`은 `giscus-board-*.css`)로 전환
- Mermaid 다이어그램은 새 토큰 색으로 다시 그림
- 전환은 누른 자리에서 퍼지는 원형 와이프(2.4). View Transitions 미지원 브라우저에서만 0.3초 색 전환(`.theme-anim`)을 폴백으로 쓰고, 모션 줄임 환경은 즉시 바뀐다

### 2.2 글꼴

| 토큰 | 글꼴 | 용도 |
|---|---|---|
| `--font-sans` | Pretendard Variable | 제목, 게시글 본문, 한글 문장 |
| `--font-ui` | JetBrains Mono (한글은 Pretendard로 대체) | 날짜·숫자·태그·메뉴·명령 (제목·한글 문장에는 쓰지 않는다) |
| `--font-mono` | JetBrains Mono | 코드 |

고정폭은 인터페이스에만 쓴다. JetBrains Mono에는 한글이 없어서 한글은 자동으로 Pretendard로 나온다(의도한 조합). 위계는 크기와 굵기로만 만든다.

`1rem`은 모바일 16px, 1024px 이상 17px이다. 아래 크기는 이 기준으로 변한다.

| 토큰 | 크기 | 쓰는 곳 |
|---|---|---|
| `--fs-3xl` | 28~42px (화면 폭에 따라) | 글 제목, 페이지 제목, 홈 첫 문장 |
| `--fs-xl` | 28px | 본문 `##`, 홈 섹션 머리 |
| `--fs-lg` | 22px | 본문 `###`, 섹션 머리 |
| `--fs-md` | 19px | `####`, 카드 제목 |
| `--fs-base` | 17~18px | 본문 |
| `--fs-sm` | 16~17px | 요약, 메타, 버튼, 경로(breadcrumb) |
| `--fs-xs` | 14~15px | 캡션 |

규칙: 제목에 한 단어만 색칠하기, 영어 대문자 라벨(ALL CAPS), 제목 위의 장식용 작은 라벨은 쓰지 않는다. 예외: 홈 기록 고리의 `LEARN` `BUILD` `DEBUG` `DOCUMENT`와 최신 글·지난 기록의 글 종류 `NOTE` `PRACTICE` `PROJECT`(사용자가 정한 표기)만 대문자로 쓴다.

### 2.3 간격 · 모서리 · 효과

- 간격은 4px 단위: `--s-1`(4) `--s-2`(8) `--s-3`(12) `--s-4`(16) `--s-5`(24) `--s-6`(32) `--s-7`(48) `--s-8`(64)
- 모서리는 **거의 각지게**: 칩·버튼 `--r-sm`(2), 카드·패널·표 `--r-md`(4), 터미널 창 `--r-lg`(6). `--r-pill`도 2px로 둔다(알약 모양 금지).
- 면 구분은 그림자가 아니라 **선(`--c-line`)과 면 색 차이**로 한다.
- `--glow`는 `none`이다. 빛 번짐으로 강조하지 않는다. "지금 여기"는 색·밑줄·`[running]` 같은 글자로 표시한다.
- 움직임은 2.4 모션 규칙을 따른다. 빛 번짐 없이 **위치·투명도·길이**만 움직인다.

### 2.4 모션

콘셉트는 **"꼭 필요한 곳만 움직인다"**. 움직임은 사용자가 무언가를 했을 때의 반응(탭 교체, 테마 전환, 목차 이동)에만 쓴다(예외: 홈 기록 고리의 점). 숫자 카운트업, 마우스를 따라다니는 장식, 스프링·떠오르기 hover, 상시 펄스는 쓰지 않는다.

| 토큰 | 값 | 용도 |
|---|---|---|
| `--ease` | `cubic-bezier(.2,.7,.2,1)` | 모든 모션의 곡선 (빨리 가서 부드럽게 멈춤) |
| `--dur-fast` | .15s | 색·테두리 변화 |
| `--dur-mid` | .35s | hover 이동, 프롬프트 `>` 등장 |
| `--dur-slow` | 1.2s | 한 번의 재생 길이 상한 |

| 종류 | 어디에 | 동작 |
|---|---|---|
| 섹션 맞춤 | 홈, 1024px 이상 | 스크롤을 멈추면 섹션 머리가 프로필 윗선에 맞춰진다(CSS `scroll-snap`). 조건은 4장 `.home-sec` |
| 패널 교체 | 홈 아카이브(`[data-split]`) | 왼쪽 폴더 탭을 누르거나 마우스를 올리거나 방향키로 고르면 오른쪽 패널이 바뀜: 나가는 패널은 흐려지고, 들어오는 패널은 80ms 뒤 아래 12px에서 올라오며 나타남(`opacity` + `translateY`). 고른 탭의 왼쪽 3px 막대가 `scaleY` 0→1, 면 색은 0.35초 전환 |
| 선 그림 | 홈 아카이브 패널 맨 위 `.split__art` | 탭을 바꿀 때마다 그 폴더 그림의 선이 0.9초 동안 그려지듯 나타남(`pathLength=1` + `stroke-dashoffset` 1→0, 0.12초 뒤 시작). 나갈 때는 바로 지움. 모션 줄임·JS 꺼짐에서는 처음부터 다 그려져 있다 |
| 읽기 진행선 | 게시글(날짜 있는 글) 맨 위 2px | 스크롤에 맞춰 `--c-signal` 선이 늘어남 |
| hover | `.row` | 제목 앞에 `>`가 나오고 제목이 .5em 밀림 |
| hover | 행·탭(`.row` `.split__item` `.fold` 등) | 뜨거나 커지지 않고 글자·선 색만 바뀐다 |
| hover | `↗` `→` 화살표(`.arr`) | 링크에 마우스·포커스가 가면 오른쪽 위로 2px |
| 페이지 전환 | 모든 페이지 이동 | CSS View Transitions로 0.25초 겹쳐 바뀜. 상단바는 `view-transition-name`으로 고정. 미지원 브라우저는 평소처럼 이동 |
| 탭·필터 전환 | Cloud·용어집 모듈 목록, Database 섹션 목록 | 새로 보이는 영역이 `.swap-in`으로 한 번 올라옴 (`window.swapIn`) |
| 프로필 그림 | `.author__avatar` | 올리거나 포커스하면 사람 그림이 투명해지며 뒤의 펭귄이 보인다(`--dur-mid`). 터치 기기는 누를 때마다 바뀐다(`is-flipped`, footer JS) |
| 태그 지도 이어 보기 | `/tags/` `.tag-map` | 태그에 올리거나 포커스하면 같은 글에 쓴 태그만 `--c-signal`로 남고 나머지는 `--c-text-3`로 물러난다(색만) |
| last login | 홈 소개(`.home-intro`) 상태 줄 | 지난 세션이 시작된 시각을 `localStorage`로 기억해 `last login: 2026-10-06 21:14 (3d ago)`를 보여준다(타이핑 없이). 첫 방문은 `first visit`, 저장소가 막힌 브라우저에서는 줄을 숨김 |
| 부팅 화면 | **세션 첫 페이지**에서만 약 1.2초 | 먹색 화면에 `$ tail -f learning-log` + `[ ok ]` 3줄이 찍히고 걷힘. 본문 애니메이션은 걷힐 때까지 멈춰 있음 |
| 테마 전환 | 해·달 버튼 | 누른 자리에서 새 테마가 원형(`clip-path: circle`)으로 0.55초 퍼짐. 미지원이면 0.3초 색 전환, 모션 줄임이면 즉시 바뀜. 전환 중 연타는 무시 |
| 검색 | 돋보기 | 열면 입력창 placeholder가 `$ grep -ri "검색어"`로 타이핑. 결과는 빈 화면→결과, 탭 전환 때만 시차 등장(글자를 칠 때마다 다시 재생하지 않음) |
| 목차 표시선 | 게시글 우측 목차 | 지금 읽는 항목 옆 2px 선이 `transform`으로 미끄러져 이동 |
| 기록 고리 | 홈 `.loop__dot` | 점이 고리를 4.8초에 한 바퀴 돌고 사라진다. 마우스나 포커스가 고리에 있는 동안만 다시 돈다. 한 바퀴가 보여야 뜻이 통해서 `--dur-slow` 상한의 예외. 모션 줄임이면 점이 없다 |
| 상시 | 터미널 끝 커서 | 깜빡임 (사용자 동작 없이 계속 도는 유일한 것) |

규칙:
- **무한 반복은 터미널 커서 하나뿐.** 나머지는 한 번 재생되고 끝나거나 사용자 동작에 반응한다(기록 고리의 점은 마우스·포커스가 있는 동안만 반복).
- 움직이는 속성은 `transform` `opacity` `clip-path`뿐이고, SVG 선 그림에 한해 `stroke-dashoffset`, 기록 고리의 점에 한해 `offset-distance`(둘 다 레이아웃을 바꾸지 않는다)도 쓴다. `width`·`height`·`top` 등 레이아웃 속성은 애니메이션하지 않는다.
- 페이지를 열 때 처음부터 재생되는 것은 부팅 화면(세션 첫 페이지)뿐이다. 홈은 열 때 기록 고리의 점이 한 바퀴 도는 것 말고는 움직이지 않는다. 한 번의 재생은 1.2초를 넘기지 않는다(기록 고리의 점만 4.8초).
- 새 색·그림자·그라데이션을 모션 때문에 추가하지 않는다.
- 부팅 화면은 `head/custom.html`이 `html.is-booting`을 먼저 붙여 깜빡임을 막는다. **2.2초(+페이드 0.3초 = 2.5초)가 지나면 무조건 걷고**, `prefers-reduced-motion`이거나 같은 세션의 두 번째 페이지부터는 아예 뜨지 않는다. 내용(글)을 가리는 시간을 늘리지 않는다 — 1.2초를 넘기지 않는다.
- 스크롤 등장 효과는 쓰지 않는다. 탭·필터로 새로 보이는 영역만 `.swap-in`으로 한 번 올라온다. JS가 꺼졌거나 `prefers-reduced-motion: reduce`면 모든 것이 처음부터 보인다.
- 애니메이션 끝 상태를 `forwards`/`both`로 고정하지 않는다(hover의 `transform`을 덮어쓴다). 등장은 `backwards`.

---

## 3. 레이아웃

```
┌─────────────────────────────────────────────────────────┐
│ ◔ 예린님의 학습 노트                ● Cloud ● Database ● Projects │  상단바 (고정, 반투명)
├─────────────────────────────────────────────────────────┤
│ Home / Cloud / 20일차                              views │  경로 (게시글)
├──────────┬───────────────────────────────┬──────────────┤
│ 프로필    │ 본문 (게시글은 프로필 없이 전체 폭) │ 게시글 목차 │
│ (좌측)    │                               │ (게시글 목차만 sticky) │
└──────────┴───────────────────────────────┴──────────────┘
```

- 사이트 최대 폭 `--site-max-width`(1320px). 넓은 모니터에서 줄 길이가 끝없이 늘어나지 않게 한다.
- 모든 글자는 **왼쪽 정렬**. 가운데 정렬은 빈 상태 안내문(`.empty-note`)뿐.
- 1023px 이하에서는 1열. 홈 `.journey`·`.split`도 1023px 이하에서 1열.

### 3.1 정보 구조: "모듈"이 모든 것을 잇는다

부트캠프는 5개 모듈(`_data/modules.yml`)로 나뉘고, 세 섹션은 모두 **모듈 번호(`module:`)**로 연결된다.

```
모듈 N ──┬── Cloud     일차 학습노트 (type: daily)      → 주차별 목록
         ├── Database  문제(yml) ← 풀이 글(type: practice) → 문제 옆 단계 목록
         └── Projects  결과물 1개 + 연동기 시리즈         → 사진 있는 목록
```

| 페이지 | 구조 (위에서 아래로) |
|---|---|
| 홈 `index.md` | 오른쪽 패널이 없다. 제목(`h1`)은 화면에 보이지 않게 둔다(`.visually-hidden`). **"지금 → 최근 → 전체"** 순서로 읽힌다. **소개**(`.home-intro` 위아래 두 덩어리: `$ cat ~/README.md` + 한 문장(`--fs-3xl`) + 보조 설명 + 상태·`last login` 줄 + `portfolio ↗` `github ↗` → `.home-now`: 왼쪽 최신 글 3편 `.latest`, 오른쪽 기록 고리 `.loop`(가운데에 일차와 최근 노트)) → **학습 여정**(`.journey` 2칸: 왼쪽 모듈 트랙 `.track` + 로드맵 `.roadmap` 5줄(이름 · 편수, 기간은 `title`) / 오른쪽 GitHub 잔디 `.grass`(최근 21주) + 개수 줄, 맨 아래 goal) → **지난 기록**(`.recent__list`: 첫 화면 3편 다음 글 8편을 날짜 · 제목 · 종류 한 줄씩) → **아카이브**(`.split`: 왼쪽 좁은 폴더 탭, 오른쪽 큰 선 그림 → 설명 한 줄 → 폴더 지도(Cloud 모듈별 노트 수 · Database 섹션별 개수(`/database/#problems`, `#sec-N`) · Projects 모듈별 결과물) → `전체 보기` 링크. 탭은 페이지를 이동하지 않는다. 1023px 이하는 탭이 위에 가로로). **화면을 채우려고 칸·글자를 늘리지 않는다**: 내용은 제 크기로 두고 그림(고리·선 그림)과 데이터(잔디·지난 글)로 채우며, 남는 자리는 줄 간격에 나눈다. 높이 820px 이하에서는 간격만 한 단계 줄인다. 1024px 이상은 섹션마다 한 화면 높이(섹션 머리가 왼쪽 프로필 윗선에 맞춰 멈춘다), 1023px 이하는 섹션 사이 `--s-7`. 머리는 `.section-head`. **간격 3단계**: 요소 안(제목–요약, 라벨–수치) `--s-2`~`--s-3` · 섹션 안 행·칸 `--s-2`~`--s-6`(1024px 이상은 화면 높이에 따라) · 큰 섹션 사이는 화면 높이(1023px 이하 `--s-7`). 1024px 이상에서 왼쪽 프로필 사진 윗선과 `$ cat ~/README.md` 윗선은 같은 높이(사이드바 sticky `top` = 상단바 + `--s-5`, `footer/custom.html` "홈 왼쪽 프로필"), 프로필과 본문 사이는 약 `--s-8`(테마 여백 + `.page` 왼쪽 `--s-7`). 아카이브 가운데 선 양쪽은 `--s-6`, 폴더 지도 행은 설명·전체 보기 링크와 같은 왼쪽 선에 1px 선으로 나뉜다. 방문자 뱃지·방명록 섹션은 홈에 없다. 왼쪽 프로필: 이름·소개 → GitHub·이메일 → `방명록 남기기 →`(작은 글자) — `_includes/sidebar-custom.html` `.profile-links`. 프로필은 화면을 따라다니되 안쪽 스크롤이 없다(패널이 화면보다 크면 JS가 `top`을 음수로 줘서 페이지를 내리는 동안 아래끝까지 보인다 — `footer/custom.html` "홈 왼쪽 프로필"). 그 아래 **자주 쓴 태그**(6개, 누르면 `/tags/#태그`), **기술 스택** 아이콘(글 수 많은 순 최대 5개), **개념 용어집**(모두 보기 링크만) — `_includes/home-tags.html`. 세 덩어리는 접지 않고 늘 보인다. 1023px 이하는 1열이고, 이때 프로필 소개만 맨 위에 남고 태그·기술 스택·용어집은 본문 맨 뒤로 간다 |
| Cloud `cloud.md` | 머리(`.page-intro--art`) → `.browse`: 왼쪽 **모듈 목록 5개**(`M4 이름` + `[running] N편`), 오른쪽은 고른 모듈 하나 → 이름 + 한 줄(기간 · 문제풀이 ↗ · 결과물 ↗) → **주차별 펼친 목록**(`.sheet`, 최신 주가 위, 날짜 · 요약 · N일차. 진행 중인 모듈의 최신 글에 `latest`) → 맨 아래 **원본 코드**(`_data/lecture_sources.yml` 항목이 있을 때). `/cloud/#m3`으로 그 모듈을 바로 연다 |
| Database `Database.md` | 머리(`.page-intro--art`) → `.browse`: 왼쪽 **섹션 목록**(아티팩트 · 문제와 풀이 · 게임 순서, 항상 하나만 선택. 처음엔 아티팩트가 열리고 전체 보기·초기화 버튼은 없다. 같은 항목을 다시 눌러도 그대로이고, `/database/#problems`처럼 주소로 바로 열 수 있다) → 고른 섹션 하나. **문제와 풀이**는 **모듈 칩**(M1·M2 … 모듈이 생기면 저절로 늘어남. 하나만 선택, 같은 칩을 다시 누르면 해제) → 모듈별 `.group` 묶음 안에 **문제별 펼친 목록**(`.sheet`: 왼쪽 문제 이름과 `문제 열기 ↗`, 오른쪽 Lv 단계별 풀이) (`/database/#problems-m2`처럼 주소로 그 모듈만 열기). **아티팩트**도 모듈 칩(M1·M2 …) + 걸러 보기 입력줄 → 모듈 묶음 없이 펼친 **시리즈 묶음 + 행 목록**(`.sheet`, 최신 모듈이 위, 모듈은 시리즈 이름 아래 `M2` 글자). **게임** 등 `series`가 없는 자료도 같은 행 목록. 섹션 순서·톤·설명은 `_data/database_sections.yml`(이름이 `문제`인 항목이 문제와 풀이 자리), 거기 없는 분류는 기본 모양으로 맨 뒤 |
| Projects `Projects.md` | 머리(`.page-intro--art`) → **결과물을 최신순으로 한 번에**(`.work`): 화면 사진 \| 이름 · 한 줄 소개 · 역할·기간·기술 · 버튼, 그 아래에 연동기 목록(`.sheet.work__series`). 회고 글 제목이 아니라 **무엇을 만들었는지**가 먼저 보인다. 결과물이 없는 모듈은 맨 아래 `다음 결과물`(`.roadmap`). `/projects/#m2`로 그 결과물 자리로 간다 |
| 태그 `tags.md` (`/tags/`) | 머리 → 왼쪽 목록 없이 한 칸(`.browse--single`). 첫 화면은 찾기 입력줄(`.gloss-find`) + 태그 지도(`.tag-map`: 왼쪽 대분류, 오른쪽 소분류별 태그 한 줄). 태그를 고르면 같은 자리에 `← 모든 태그`(`.tag-back`) + 같이 쓴 태그 6개(`.tag-near`) + 그 태그의 글 목록. 표기만 다른 태그(`TypeScript`·`typescript`)는 하나로 합친다. 상단 탭에는 없고 글 머리·홈의 태그로 들어온다(`/tags/#태그`) |
| 용어집 `glossary.md` (`/glossary/`) | 머리 → `.browse`: 왼쪽 모듈, 오른쪽은 걸러 보기 입력줄 + 고른 모듈의 글이 날짜순으로 접힌 목록(`.folds--terms`). 접힌 줄에도 그 글의 용어 이름이 보이고, 펼치면 용어 · 설명. 입력하는 동안은 모든 모듈에서 맞는 용어만 펼쳐 보인다. 상단 탭에는 없고 홈 왼쪽 "개념 용어집" 제목으로 들어온다. 글의 개념 카드(`- **용어**` + 하위 목록)를 빌드 때 자동 수집: 첫 하위 항목이 설명, 행을 누르면 그 글로 이동 |
| 방명록 `guestbook.md` (`/guestbook/`) | 머리(`.page-intro`, 안내 문구 포함) → 방명록 한 칸(`.guestbook--wide`, 글 폭 `--measure`, 같은 giscus 스레드). 홈 왼쪽 프로필의 `방명록 남기기 →`(`.profile-links`)로 들어온다 |
| 게시글 | 제목 → (선택) `#` 부제목 → 요약(`excerpt`) → 태그 → 본문 → 이전/다음 → **관련 글**(같은 태그 최대 3편, 자동) → 댓글. 제목·본문은 `--measure` 폭. 우측 목차(`##`부터)는 상자 없이 왼쪽 1px 선 하나, 이전/다음은 상자 없이 위쪽 1px 선 |

**글을 아낀다**: 세 폴더 페이지의 머리 설명은 한 문장, Database 자료 목록에는 제목만 둔다(`description`은 `title`로 뜨고, 낱말로 거르는 동안에만 `[data-desc]`가 보인다). Cloud 주차 목록은 일차·요약·날짜만(태그 없음), Projects 결과물은 한 줄 소개와 역할·기간·기술만, 연동기는 제목만 쓴다.

**한 번에 하나만 보인다**: 항목이 많은 Cloud·Database·용어집은 모든 것을 늘어놓지 않는다(Projects는 최대 5개라 사진과 함께 다 보여 준다). 왼쪽에서 하나를 고르면 오른쪽에 그것만 나오고, 고른 것은 접지 않고 다 보여 준다(`.sheet`). 용어집만 접는다(`.fold`). 덩어리 사이는 `--s-7`~`--s-8`로 띄운다.

섹션 페이지(Cloud/Database/Projects)는 사이드바가 없으므로 본문이 사이트 폭 전체를 쓴다.

### 3.2 글 front matter 규칙 (디자인이 읽는 값)

| 글 종류 | 필수 | 선택 |
|---|---|---|
| Cloud 학습노트 | `categories: [Cloud]`, `type: daily`, `module: N`, `summary`, `excerpt` | `tags` (글 머리·태그 페이지에 표시). `summary`는 Cloud 주차 목록 한 줄, `excerpt`는 목록·검색 요약 |
| Cloud 문제풀이 | `type: practice`, `module: N`, `topic`, `level_order` | 제목을 `Lv1 · 제목` 형식으로 쓰면 단계 라벨이 자동 분리됨 |
| Projects 결과물 | `categories: [Projects]`, `module: N` (type 없음), `project_name`, `tagline`(무엇을 만들었는지 한 줄, 없으면 excerpt), `role`, `period`, `team`(인원 수), `stack`(없으면 tags), `thumb`(`/assets/images/projects/이름.webp`, 1600×1000) | `banner_emoji`, `live_url`, `repo_url`, `tags` |
| Projects 연동기 | `type: practice`, `module: N`, `topic`, `level_order` | `tags` (첫 번째가 칩으로 표시) |
| Cloud 원본 코드 (yml) | `dir`, `module`, `title`, `desc` (`_data/lecture_sources.yml`) | `dir`은 `C:\Lecture` 아래 폴더 이름이자 `assets/code/lecture/` 아래 폴더 이름. 파일은 `scripts/sync-lecture.ps1`로 텍스트 파일만 복사(이미지·jar 제외, 비밀번호 줄은 가림) |
| Database 문제 (yml) | `category: "문제"`, `title`, `url` | `module`, `topics: ["풀이 글의 topic"]` |
| Database 자료 (yml) | `category`, `title`, `url` 또는 `file` | `description`, `module`(적은 자료가 하나라도 있는 섹션은 모듈별 `.group` 묶음 + 맨 뒤 "모듈 없음", 하나도 없으면 묶음 없이 목록 하나), `series`·`num`·`short`(섹션에 `series`가 하나라도 있으면 시리즈 묶음 + 행 목록으로 나온다. 한 개짜리 자료는 모듈마다 맨 뒤 모듈 이름 묶음에 모인다. 같은 `series`는 yml에 적은 순서대로, `num`은 번호, `short`는 묶음 안에서 보일 짧은 제목). 새 category는 `_data/database_sections.yml`에 `name`·`emoji`·`tone`·`desc` 한 줄 추가 |

---

## 4. 컴포넌트 카탈로그

새 화면을 만들 때 **아래 클래스를 조합**한다. 비슷한 것을 새로 만들기 전에 여기서 찾는다.

| 클래스 | 설명 |
|---|---|
| `.is-cloud` `.is-database` `.is-projects` | 요소에 붙이면 `--cat` 색이 정해진다. 아래 컴포넌트들이 이 색을 쓴다. |
| `.is-signal` | 카테고리가 아닌 페이지(태그·용어집·방명록)의 머리(`.page-intro`)에 붙이면 `--c-signal` 색을 쓴다. |
| `.cat-label` | 카테고리 색 글자만 있는 표시 |
| `.page-intro` (+ `__title` `__desc` `__stats`) | 섹션 페이지 머리. 밑줄 앞부분만 카테고리 색 |
| `.page-intro--art` (+ `.page-intro__text`) | Cloud·Database·Projects 머리: 왼쪽 글, 오른쪽 폴더 선 그림. 그림은 `_includes/folder-art.html key="cloud"`(홈 아카이브와 같은 파일). 1023px 이하 1열 |
| `.section-head` (+ `__aside`) | 제목 + 오른쪽 보조 정보 |
| `.row-list` > `li` > `a.row` | **기본 목록.** `.row__date` `.row__main`(`.row__title` `.row__sub`) `.row__aside` |
| `.row--numbered` + `.row__num` | 순서가 있는 시리즈(1편, 2편…)에만 |
| `.group` (+ `__head` `__key` `__title` `__count`) | 모듈/주제/분류 묶음 머리. Database 문제와 풀이에서도 모듈 묶음에 쓴다(`data-mod`, 모듈 번호 1~5와 "모듈 없음"만 그려진다) |
| `.tabs` > `.tab.is-active` (+ `.tab__count`), `.tab-panel` | 탭 전환 |
| `.panel` | 선으로 구분된 어두운 면 |
| `.chip-list` > `.chip` | 태그, 키워드 (색 없음) |
| `.btn-line` / `.btn-solid` | 보조 버튼 / 주요 버튼 (화면당 주요 버튼 1개) |
| `.browse` > `.browse__nav` + `.browse__main` (+ `__title` `__facts`) | Cloud·Database·태그·용어집의 뼈대. 왼쪽 15rem 목록(스크롤해도 따라옴)은 홈 아카이브의 `.split__item`을 그대로 쓰고, 오른쪽에 고른 것 하나만 보인다. Cloud·용어집은 `[data-browse]` + `role="tablist"`(`[data-tab]`/`[data-panel]`, 방향키·Home·End, 누르면 주소가 `#mN`으로 바뀜, 동작은 `footer/custom.html`), Database는 `[data-filter]`/`[data-sec]`(동작은 `Database.md`). 태그는 왼쪽 목록이 없는 `.browse--single` + `[data-tag-view]`. 1023px 이하는 목록이 위로 올라가 옆으로 넘기는 밑줄 탭이 된다 |
| `.module-panel` | `.browse` 오른쪽에서 고른 하나의 내용(Cloud·용어집의 모듈, 태그 하나) |
| `.sheets` > `.sheet` (+ `__head` `__name` `__meta` `__body` `__note`) | **목록 페이지의 기본 틀.** 왼쪽 9.5rem에 묶음 이름과 보조 글자, 오른쪽에 `.row`(날짜 · 제목 · 보조)나 `.steps`. 접지 않고 다 보여 준다. 주차·원본 코드·자료 묶음·문제·연동기가 함께 쓴다. `__note`는 휴일·프로젝트 기간 같은 조용한 한 줄. 640px 이하 1열. 태그 지도(`.tag-map__topic`)도 같은 칸 폭을 쓴다 |
| `.folds.folds--terms` > `details.fold` (+ `__head` `__name` `__meta` `__count` `__body`) | 접는 목록. 용어집에서만 쓴다: 머리 한 줄(`+`/`−` · 글 이름 · 그 글의 용어들 · 개수), 펼치면 용어와 설명 |
| `.problem__open` | 문제 이름 아래 `문제 열기 ↗` 링크 |
| `.steps` > `.step` (+ `__lv` `__title`) | 풀이 단계 목록 (단계 글자 · 제목) |
| `.jump-nav--sub` > `.jump[data-mod]` / `.jump[data-smod-chip]` | Database 섹션 안의 모듈 글자 탭(`M1`·`M2`, 하나만 선택, 같은 칩을 다시 누르면 해제, 고른 것은 2px `--cat` 밑줄). `data-mod`는 문제와 풀이(숫자는 문제 수), `data-smod-chip`은 아티팩트(숫자는 자료 수). Cloud의 문제풀이 링크는 `#problems-m모듈번호`로 연결한다 |
| `.track` (+ `__wrap` `__mods` `__mod.is-done/.is-current/.is-upcoming` `__seg` `__fill` `__key` `__name` `__now`) | 홈 모듈 트랙. 모듈 칸 너비 = 그 모듈의 날짜 길이(`flex-grow`, 시작일은 `_data/module_schedule.yml` → 앞 모듈 end 다음 날 → 남은 기간을 남은 모듈 수로 나눔), 칸 안 채움 = 지난 날짜 비율. 예정 모듈은 점선. 칸 이름 `__key`는 `/cloud/#mN` 링크. 칸이 8rem보다 좁을 때(컨테이너 쿼리)와 640px 이하는 M번호만 보이고, 이름은 아래 `.roadmap`이 보여 준다. 막대 높이 6px |
| `.src-links` · `.row.code-popup-trigger` | Cloud 모듈 패널의 "원본 코드" 목록. `.sheet` 안에 `.row-list`를 두고, 행 전체가 코드 팝업을 여는 버튼이다(`code-popup.html`을 `trigger=false`로 불러 데이터만 내보내고, 버튼은 `class="row code-popup-trigger" data-dir="lecture/<폴더>"`로 직접 만든다). 새 컴포넌트를 만들지 않고 `.row`의 버튼 변형만 `site.css` 11장에 둔다. 왼쪽 폴더 이름(`01_Git` 등, 11.5rem 칸, 640px 이하에서는 윗줄에 폴더 이름·수업 기간, 아랫줄에 제목) · 제목 · 오른쪽 `수업 기간 · N개 ▸`(예: `10.26 – 10.27 · 49개`). 설명은 행 위에 올리면 `title` 툴팁으로만 보인다. 수업 기간은 `scripts/sync-lecture.ps1`이 `_data/lecture_dates.yml`에 만든다(복사한 파일 수정일의 최소~최대, 손으로 고치지 않는다) |
| `.res-section` | Database 섹션 하나. `is-색이름`으로 톤 지정. 다른 카테고리 탭의 색(Cloud 시안·Projects 앰버)은 톤으로 쓰지 않는다. 아티팩트는 `database` 톤 |
| `.row__file` | 링크와 첨부파일이 둘 다 있는 자료의 행 아래 파일 링크. `series`가 없는 자료 섹션(게임 등)도 `.row-list--series` 행으로 나오고 오른쪽에 도메인이 보인다 |
| `.sheet.series` | 자료 시리즈 묶음(이름, 그 아래 `M2 · N개`). 자료에 `series`가 있는 섹션에서 쓰고, 최신 모듈부터 나열한다. 한 개짜리 자료는 모듈마다 맨 뒤 **모듈 이름** 묶음에 모은다. 안에는 `.row-list.row-list--series` > `a.row`(번호 · 제목 · `↗`). 시리즈 안에 `num`이 하나라도 있으면 모든 행에 번호 칸을 둔다(번호 없는 행은 흐린 `-`, `.row__num--none`) |
| `.gloss-find[data-series-find]` | 시리즈가 있는 자료 섹션(아티팩트)의 걸러 보기 입력줄(`/glossary/`의 `.gloss-find` 재사용, 모듈 칩 `.jump[data-smod-chip]` 아래). 검색 범위는 제목·설명이고, 맞는 자료가 없는 시리즈는 숨긴다. 한 개짜리 자료는 맨 뒤 모듈 이름 묶음에 모여 있고, 거르는 동안에는 줄마다 모듈을 본다(`li[data-smod]`). 동작은 `Database.md`의 인라인 스크립트 |
| `.journey` (+ `__track` `__log` `__label` `__count` `__goal`) · `.grass` | 홈 학습 여정. 상자 없이 위아래·사이 1px 선, 두 칸은 3:2. 왼쪽은 모듈 트랙과 로드맵, 오른쪽은 GitHub 잔디 하나와 큰 숫자 두 칸(기록한 날 · 전체 글)만 둔다. `.grass`는 ghchart 1년치 이미지를 최근 21주만 보이게 자른 링크(GitHub 프로필)이고, 다크에서만 색 반전 필터를 건다 |
| `.chip--btn[data-search]` | 누르면 검색창이 열리며 그 단어로 검색 |
| `.sr-*` | 검색 결과 (탭, 그룹, 항목) |
| `.theme-toggle` | 상단바 라이트/다크 전환 버튼 (`_includes/masthead.html`) |
| `.page__content img.is-zoomable` | 글 안 화면 사진. 1px 테두리가 붙어 흰 화면도 배경과 구분된다. 누르면 크게 보인다 |
| `img[data-src-light]` | 라이트 테마에서 다른 주소로 바뀌는 외부 이미지 |
| `.works` > `.work` (+ `__shot` `__body` `__tagline` `__facts` `__links`, `.work--text`) | Projects 결과물 하나. 왼쪽 16:10 화면 사진(장식이라 `alt=""`), 오른쪽 설명(이름은 `.browse__title`), 사이는 1px 선. 1023px 이하는 사진이 위로, 사진이 없으면 `--text` 1열. 버튼은 모두 `.btn-line` |
| `.project-hero` | 게시글 안 프로젝트 소개 박스 |
| `.term` (+ `__bar` `__path` `__now` `__body` `__cmd` `__cursor`) | 터미널 창. `/guestbook/`과 404에서 사용. `__now`(제목줄 오른쪽 상태 문구)는 글자를 보조색(`--c-text-2`)으로 쓰고 앞의 `●` 점만 `--c-signal`로 칠한다(점 하나로 상태를 알리고 글자는 차분하게 두려고). `.term__cmd`는 앞에 `$ `가 자동으로 붙는다 |
| `.pbar` (+ `__fill`) | 4px 얇은 진행 막대. 움직이지 않는다 |
| `.arr` | `↗`(밖·폴더로) `→`(글로) 링크 화살표. 링크 hover·포커스 때 오른쪽 위로 2px |
| `.split` (+ `__nav` `__item` `__idx` `__panes` `__pane` `__art` `__more`) + `[data-split]` | 홈 아카이브 스플릿 탭. 1024~1199px에서는 탭 칸이 좁아 `01` 번호를 숨긴다. 왼쪽 `__nav`는 `role="tablist"`, 폴더 이름 `__item`은 `<button role="tab">`(`aria-selected`, 고른 탭만 `tabindex=0`)이라 누르거나 마우스를 올리거나 ↑↓←→·Home·End 키로 패널만 바꾸고 **페이지는 이동하지 않는다** — 이동은 패널 아래 `__more`(`Cloud 전체 보기 ↗`). 탭은 `01` 번호(`__idx`) + 폴더 이름(`--fs-md`), 그 아래 개수, 고른 탭은 왼쪽 3px `--cat` 막대(`::before`, `scaleY`) + `--c-surface` 면. 패널(`role="tabpanel"`)은 한 칸에 겹쳐 두고 `.is-on`만 보인다. 패널 안 순서는 선 그림 `__art`(패널 폭에 맞춰 240:96 비율로 크게, 최대 34vh, 화면 높이 820px 이하 28vh, 1023px 이하 12rem, `preserveAspectRatio="xMinYMid meet"`) → 설명 → 폴더 지도(`.folder__list`) → `__more`. 1023px 이하는 탭이 위에 가로로, 고른 탭은 2px `--cat` 밑줄. 가운데 선은 탭 개수와 상관없이 패널 높이만큼 이어진다(`align-items: stretch`) |
| `.home-intro` (+ `__text` `__cmd` `__lead` `__sub` `__meta` `__status` `__links`) | 홈 첫 화면. 명령 한 줄(`.term__cmd` 재사용, `$ ` 자동) + `--fs-3xl` 한 문장 + 보조 설명 + 상태 줄 + 버튼. 1024px 이상에서 `$ cat` 줄은 `.35em` 올려 글자 윗선이 프로필 사진 윗선과 같은 높이에 온다 |
| `.loop` (+ `__ring` `__dot` `__node` `__node--1~4` `__key` `__cmd` `__n` `__edge` `__core`) | 홈 기록 고리. 네 모서리에 `LEARN`(Cloud 노트 수, `/cloud/`) → `BUILD`(결과물 수, `/projects/`) → `DEBUG`(문제풀이·연동기 수, `/database/#problems`) → `DOCUMENT`(전체 글 수, `/tags/`) → 다시 `LEARN`. 1px 고리 `__ring`이 칸 가운데를 지나고 방향 글자(→ ↓ ← ↑)가 그 위에 얹힌다. 가운데 `__core`는 지금(일차 · 최근 노트). 칸은 윗선 2px과 이름이 `--cat`(DOCUMENT는 `--c-signal`) + `--c-surface` 면. 화면이 커지면 칸은 그대로 두고 고리만 길어진다. 640px 이하는 칸 폭만 줄고 고리 모양은 그대로 |
| `.roadmap` > `.roadmap__stop.is-done/.is-current/.is-upcoming` (+ `__main` `__st` `__name` `__meta` `__res`) | 홈 학습 여정의 모듈 로드맵. 한 줄 = `[done]`/`[running]`/`[todo]` · `M번호 이름` · 노트 수(기간은 `title`), 줄을 누르면 `/cloud/#mN`(Cloud가 그 모듈 탭을 연다), 결과물이 있는 모듈은 오른쪽 `결과물 ↗`. 기간은 `module_schedule.yml`, 없으면 트랙 시작일(M1 = 부트캠프 시작)과 마지막 모듈만 부트캠프 끝날로 채우고 모르는 끝은 비운다. 위의 트랙 칸 `.track__key`도 같은 주소로 가는 링크지만 키보드 순서에서는 빠진다(`tabindex=-1`, 같은 곳을 두 번 지나지 않게) |
| `.home-sec` | 홈 섹션 묶음. 1024px 이상에서 `min-height`가 화면 높이 − 상단바(`--fixed-offset`)라 100% 배율에서 한 섹션씩 보인다. 내용이 더 길면 늘어난다. 스크롤은 섹션 머리에 맞춰 멈추고(`scroll-snap-type: y mandatory`), 화면 높이가 760px보다 낮거나 모션 줄임이면 머리 근처에서만 맞춘다(`proximity`). 검색을 연 동안은 끈다. `.home-intro`도 같은 규칙이고 높이만 `--s-5` 더 뺀다. 760px 이상에서는 푸터에도 멈춘다. 1023px 이하는 위 여백 `--s-7`. 안의 `.section-head` 아래 `--s-5`, 제목은 `--fs-xl`. 남는 높이는 섹션 아래에 몰지 않고 줄 간격(`vh`를 쓴 `clamp()`, 위아래 끝은 `--s-*`)에 나눈다. 그림은 늘리지 않는다 |
| `.home-now` · `.latest` (+ `__meta` `__title`) · `.recent__list` | 홈 첫 화면 아래쪽 2칸(1023px 이하 1열): 최신 글 3편(날짜·종류 위, 제목 아래 두 줄까지) \| 기록 고리. 그다음 8편은 "지난 기록"의 `.row` 한 줄씩. 학습노트는 제목이 "[MN] N일차 · 주제" 형식이라, `summary`(한 문장)를 제목 자리에, 제목에서 떼어 낸 "N일차"를 종류 자리에 쓴다(`summary`가 없으면 제목 그대로) |
| `.post-lead` | 글 제목 아래 요약(`excerpt`). 모든 글에 나온다. 본문에 `#` 부제목이 있으면 그 아래로 옮긴다(`footer/custom.html` 0번) |
| `.row__kind` · `.folder__n` · `.profile-links` (+ `__sub`) | `.recent__list` 행 오른쪽 끝의 종류 글자(`N일차`·`PRACTICE`·`PROJECT`, 고정폭 `--c-text-3`) · 폴더 지도 행 오른쪽 개수 · 프로필 바로가기(방명록 작은 글자 링크) |
| `.swap-in` | 탭·필터로 새로 보이는 영역의 등장. `window.swapIn(el)`이 붙였다 뗀다 |
| `html.is-booting` / `.is-leaving` | 세션 첫 페이지 부팅 화면(의사 요소). `head/custom.html`이 붙이고 떼므로 직접 쓰지 않는다 |
| `.toc__marker` | 목차 활성 항목 표시선 (JS가 만듦, `nav.toc.has-marker`) |
| `html.theme-wipe` | 테마 전환 원형 와이프 중에만 붙는 클래스 (JS) |
| `.read-progress` | 게시글 맨 위 읽기 진행선 (JS가 만듦) |
| `.empty-note` | "아직 글이 없습니다" 안내 |
| `.code-popup-trigger` | "원본 코드 보기" 버튼. 게시글 안(`{% include code-popup.html dir="..." %}`, 글 하나에 1개)과 Cloud 모듈 패널의 `.src-links` 행(`.row.code-popup-trigger`)이 같은 팝업·JS를 쓴다 |
| `.code-popup` (+ `__win` `__actions` `__btn` `__list` `__row` `__body`) | 원본 코드 팝업. 터미널 창(`.term`) 재사용, 폴더→파일 트리를 `__list`/`__row`로 탐색하다가 파일을 고르면 `__body`(코드 블록 색)에 내용을 보여줌 |
| `.code-popup__tabs` > `.code-popup__tab` (+ `__note`, `__mark`) | 코드 팝업에서 `.java` 옆에 `X.out.txt`(실행 결과)가 있으면 나타나는 `코드 / 실행 결과` 탭. `.out.txt`는 목록에 안 나오고 `.java` 행에 `+ 실행 결과` 표시가 붙는다 |
| `.related-posts` | 글 하단 관련 글 묶음(`.sheet`: 왼쪽 제목, 오른쪽 날짜 · 글 제목). 본문·목차가 float라 `clear: both`가 필요하다 (`.pagination`과 같은 이유) |
| `.author__avatar` | 왼쪽 프로필 그림. 1024px 이상에서는 그림·이름·소개·링크·방명록을 가운데로 맞추고, 그 아래 태그·기술 스택·용어집은 왼쪽 맞춤 그대로다. 사람(`profile-person.webp`, `_config.yml`의 `avatar`)은 `img`, 펭귄(`profile-penguin.webp`)은 링크의 배경이다. 둘 다 256px 정사각 WebP라 바꿀 때 같은 크기로 넣는다 |
| `.home-side` (+ `__group` `__head` `__tags` `__stack`) | 홈 왼쪽 프로필 아래 바로가기. 개념 용어집 → 기술 스택 → 자주 쓴 태그 순서로 접지 않고 늘 보여 준다. "개념 용어집"·"자주 쓴 태그" 제목(`--fs-sm` 굵게) 자체가 `/glossary/`·`/tags/` 링크다. 용어는 두 줄, 태그는 글자만 6개. `__stack`은 `_data/skills.yml` 기준 글 수가 많은 기술 아이콘 최대 5개(skillicons 이미지, 1열에서는 `max-width: 17.5rem`). 1023px 이하에서는 `.sidebar`를 `display: contents`로 풀어 프로필 소개 → 본문 → `.home-side`(용어집·기술 스택·태그) 순서로 `order` 정렬한다(눈에 보이는 순서만 바뀌고 탭·읽기 순서는 DOM 순서인 프로필 → 태그 → 본문이다. 이 폭에서는 `display: contents`라 아래 "홈 왼쪽 프로필" sticky 계산은 의미가 없다). 태그·기술 스택·용어집 링크를 담은 `_includes/home-tags.html`을 `_includes/sidebar-custom.html`이 홈(`home_side: true`)에서만 불러온다 |
| `.tag-map` (+ `__topic` `__head` `__name` `__total` `__branches` `__branch` `__label` `__tags` `__n` `__more`) · `.tag-near` · `.tag-back` | `/tags/` 태그 지도: `.sheet`와 같은 칸 폭. 왼쪽 대분류(`--fs-base` 굵게), 오른쪽에 소분류(`--c-signal`)와 태그(회색, 5편 이상은 `--c-text`)가 한 줄씩. 분류는 `_data/tag_map.yml`, 안 적은 태그는 맨 아래 "아직 분류 전"에 모인다. 많이 쓴 5개만 보이고 나머지는 `+N`. 태그에 올리거나 포커스하면 같은 글에 쓴 태그만 밝게 남는다(`is-tracing` `is-linked`, 찾는 동안은 `is-finding`, footer JS `[data-tag-map]`). 640px 이하는 1열 · 고른 태그의 "같이 쓴 태그" 줄(JS가 붙인다) · 맨 위 `← 모든 태그` 링크 |
| `.gloss-find` (+ `__prompt` `__input`) | `/glossary/` 걸러 보기 입력줄. `/tags/`의 태그 찾기도 같은 모양(`[data-tag-find]`: 태그·소분류·대분류 이름에서 찾고, Enter는 이름이 똑같은 태그, 없으면 첫 태그를 연다). `[data-gloss-find]`, `[data-gloss-item]`, `[data-gloss-group]` 속성을 `footer/custom.html`이 쓴다. 결과 개수는 `.jump-status`(`[data-gloss-status]`·`[data-tag-status]`)에 표시 |
| `.guestbook` (+ `__hint` `__box` `__loading`) | 방명록. 터미널 창(`.term`)을 재사용하고 giscus 위젯이 들어온다(`_includes/guestbook.html`). 지금은 `/guestbook/`(`wide=true`)에서만 쓴다. 위젯은 화면에 가까워질 때 불러온다. 반응(이모지)은 끈다. giscus iframe 안의 모양은 사이트 CSS가 닿지 않아서 `assets/css/giscus-dark.css`·`giscus-light.css`(giscus 기본 테마 + 모양만 더함)로 정한다: 입력창은 2줄 높이로 고정, 댓글 목록(`.gsc-timeline`)은 `max-height: 16rem`에서 안쪽 스크롤 |
| `.guestbook--wide` · `.guestbook__more` | `/guestbook/` 전체 보기 방명록(`include guestbook.html wide=true`). 위젯 최소 높이 12rem. 폭은 `--measure`까지. giscus 테마는 댓글 목록 스크롤 제한이 없는 `assets/css/giscus-board-dark.css`·`giscus-board-light.css`(입력창 3줄)를 쓴다. `__more`는 좁은 방명록(wide 없이 include)의 전체 보기 링크 — 지금은 쓰는 곳 없음 |
| `.toc__toggle` · `nav.toc.has-toggle` / `.is-open` | 게시글 목차 접기. 1023px 이하(1열)에서만 쓴다: 목차를 본문 위에 펼치지 않고, 경로(breadcrumb) 줄 아래 오른쪽의 `목차 보기` 버튼(연한 면 색 `--c-surface` + 테두리)으로 접어 둔다. 누르면 버튼 아래로 패널(`.toc__menu`, `min(22rem, 100vw - 2 * --s-4)`)이 열리고, 항목 선택·바깥 클릭·Esc로 닫힌다. 1024px 이상은 기존 오른쪽 고정 목차. 버튼은 JS(`footer/custom.html` "목차 접기")가 만들고 `.page__inner-wrap`에 `.has-toc-toggle`을 붙인다. 위치·접힘 규칙은 모두 이 클래스 아래에 있어서(`:has()` 미사용) JS가 꺼지면 목차가 본문 위에 그대로 펼쳐진다. 패널은 본문 위에 뜨므로 `--shadow-pop`을 쓴다. 키보드: `aria-expanded`·`aria-controls`, Esc로 닫으면 포커스가 버튼으로 돌아오고 Tab으로 밖으로 나가도 닫힌다. 640px 이하에서 버튼 높이 2.5rem |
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
| 글 front matter | 제목 아래 정보줄: 모듈 · 날짜 · 읽는 시간 · 시리즈 위치(누르면 글 아래 시리즈 상자로) — `_includes/page__meta.html`. 태그(누르면 `/tags/#태그`)는 같은 파일에서 그려지지만, 본문 첫 `#` 줄(부제목)이 있으면 `footer/custom.html`이 그 줄 바로 아래로 옮긴다(`.post-meta__tags`, 부제목은 `.has-tags`). 부제목이 없는 글은 정보줄에 남는다 |
| `type: practice` + `topic` | 본문 아래, 이전/다음 글 위에 시리즈 목록(`.sheet.series-bar`): 왼쪽 시리즈 이름과 `2/3`, 오른쪽 `.steps`(지금 글은 카테고리 색). 문제풀이는 `문제 열기 ↗` 링크 |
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
- Projects 결과물 글은 `thumb`(화면 사진)·`tagline`·`role`·`period`·`team`·`stack`이 목록에 보이고, `live_url`·`repo_url`이 있으면 버튼이 붙는다. `banner_emoji`는 목록에 쓰지 않는다.

---

## 6. 외부 위젯 예외

외부 이미지 서비스는 CSS 변수를 못 읽기 때문에 **URL에 색을 직접 넣는 것만 예외로 허용**한다. 토큰을 바꿨다면 이곳도 같이 바꾼다.

| 위젯 | 파일 | 색 파라미터 |
|---|---|---|
| 조회수 뱃지 | `_includes/footer/custom.html` | `left_color=161B22` `right_color=0F766E` (흰 글자라 라이트 포인트 색) |
| 댓글 (utterances) | `_config.yml` | `theme: "github-dark"` (라이트에서는 스크립트가 `github-light`로 전환) |
| 방명록 (giscus) | `_config.yml` `giscus`, `_includes/guestbook.html` | `data-theme`: 다크 `assets/css/giscus-dark.css` / 라이트 `giscus-light.css`의 절대 주소(테마 전환 시 `themechange` 이벤트로 iframe에 전달). `/guestbook/`은 댓글 목록 스크롤 제한이 없는 `giscus-board-dark.css`·`giscus-board-light.css`를 쓴다. 두 파일은 색을 바꾸지 않고 giscus 기본 테마를 `@import`한 뒤 모양만 더한다. giscus는 https로 공개된 CSS만 불러오므로 로컬 미리보기(`jekyll serve`)에서는 이 모양이 적용되지 않을 수 있고, 배포된 주소에서 두 테마를 눈으로 확인한다. `category_id`가 비어 있으면 "준비 중" 안내만 보인다 |
| GitHub 잔디 (ghchart) | `index.md` | `0F766E`(라이트 signal). 라이트는 그대로, 다크는 CSS 필터로 반전(`.grass img`) |
| 라이트 테마 위젯 | `_includes/home-tags.html` | 각 `<img>`의 `data-src-light` (skillicons: `theme=light`) |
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
- [ ] 새 모션이 2.4 규칙(사용자 동작에 반응하는 것만, transform·opacity·clip-path만(SVG 선은 stroke-dashoffset), 1.2초 이내, 무한 반복은 커서 하나뿐. 홈 기록 고리만 예외)을 지키는가?
- [ ] `prefers-reduced-motion: reduce`에서 내용이 모두 보이는가? (`.split__pane`이 숨긴 채 남지 않는가)
- [ ] 부팅 화면이 2.5초 안에 걷히는가? 같은 세션 두 번째 페이지에서 안 뜨는가?
- [ ] hover `transform`이 `animation` 고정(`forwards`/`both`)에 덮이지 않는가?
