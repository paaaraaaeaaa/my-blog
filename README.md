# 예린님의 학습 노트

> 174일 부트캠프(2026.08.26 ~ 2027.02.16)를 하루 단위로 기록하는 학습 블로그

**🔗 https://paaaraaaeaaa.github.io/my-blog/**

매일 배운 내용과 부딪힌 시행착오를 남겨서, 몇 달 뒤 다시 읽었을 때 "그때보다 늘었다"를 확인할 수 있는 블로그를 만들고 있어요.

<br>

## 목차

- [사이트 구성](#사이트-구성)
- [주요 기능](#주요-기능)
- [기술 스택](#기술-스택)
- [폴더 구조](#폴더-구조)
- [글 쓰는 법](#글-쓰는-법)
- [데이터 파일로 관리하는 것들](#데이터-파일로-관리하는-것들)
- [디자인 시스템](#디자인-시스템)
- [로컬에서 실행하기](#로컬에서-실행하기)
- [AI Agent와 함께 쓰기](#ai-agent와-함께-쓰기)

<br>

## 사이트 구성

부트캠프는 **6개 모듈**로 나뉘고, 세 섹션은 모두 모듈 번호(`module:`)로 연결돼요.

```
모듈 N ──┬── ☁️ Cloud      일차별 학습노트        → 주 단위 달력
         ├── 🗄️ Database   문제 ← 풀이 글 + 자료  → 문제 카드 아래 레벨별 풀이
         └── 🚀 Projects   모듈 결과물 + 연동기    → 모듈 타임라인
```

| 페이지 | 내용 |
|---|---|
| **홈** | 오늘이 몇 일차인지, 수료까지 D-day, 출발부터 수료까지의 궤적, 이번 주 기록, 섹션 바로가기, 최근 글, GitHub 잔디 |
| **Cloud** | 6개 모듈 스테이지를 골라 보고, 모듈마다 학습노트를 주차 × 월~금 달력으로 봐요 |
| **Database** | 받은 문제와 직접 푼 풀이(Lv1 → Lv2 → Bonus)를 한 카드에 묶고, 게임·아티팩트 같은 자료를 섹션별로 모아요 |
| **Projects** | 모듈마다 하나씩 나오는 결과물(총 6개)과, 결과물을 만들며 가장 오래 막혔던 연동 과정을 기록한 연동기 |

<br>

## 주요 기능

**홈 대시보드**
- `N일차`는 첫 학습노트 날(8/27)을 1일차로, 주말과 공휴일(`_data/holidays.yml`)을 뺀 평일 기준. 진행률은 출발일(8/26)부터 달력 기준으로 자동 계산
- 이번 주 월~금 중 학습노트를 쓴 날을 점으로 표시
- 수료까지 모듈 진척 막대 (결과물 글이 있으면 완료로 자동 판단)
- 자주 쓴 태그 · 기술 스택 아이콘을 글 태그에서 자동 추출
- 매번 바뀌는 개발 명언

**검색** (상단 돋보기)
- 제목 · 태그 · 요약 · 본문을 한 번에 검색, 한글 단어 중간도 찾아요 ("브랜치" → "브랜치를", "브랜치별")
- 결과를 **전체 / Cloud / Database / Projects** 탭으로 나눠서 보여줘요
- 검색어 하이라이트와 본문 속 해당 부분 미리보기, Enter로 첫 결과 이동, Esc로 닫기

**Database 섹션 고르기**
- 처음에는 아티팩트가 열려 있고, 섹션 칩(아티팩트 · 문제와 풀이 · 게임)을 누르면 그 섹션으로 바뀌어요. 전체 보기는 없어요
- `/database/#problems`처럼 주소로 들어오면 그 섹션이 열려요
- 문제와 풀이는 모듈별로 묶여 있고, `/database/#problems-m2`처럼 들어오면 모듈 2의 문제만 열려요 (Cloud의 모듈별 "문제풀이" 타일이 이 주소로 연결돼요)

**게시글에서 자동으로 적용되는 것**

| 쓰는 방법 | 결과 |
|---|---|
| 문단·목록 맨 앞에 💡 🔴 🟢 ⚠️ 🚨 | 색 콜아웃 박스 |
| `- **용어**` + 하위 목록 | 개념 카드 |
| 15줄 넘는 코드 블록 | 접기 / 펼치기 |
| 모든 코드 블록 | 복사 버튼 |
| ` ```mermaid ` | 다이어그램 (사이트 색으로) |
| 표 | 좁은 화면에서 가로 스크롤 |

그 밖에 제목 아래 정보줄(모듈 · 날짜 · 읽는 시간 · 태그), 풀이·연동기 시리즈 진행 표시, 코드 언어 라벨, 맨 위로 버튼, 오른쪽 목차, 이전 / 다음 글, 조회수 뱃지, utterances 댓글이 있어요.

**사이트 기본기**: 한국어(`lang="ko-KR"`) 설정, `sitemap.xml` · `feed.xml`(RSS) 자동 생성, 파비콘, 404 페이지, 모바일 전용 메뉴, 검색 데이터 지연 로딩.

<br>

## 기술 스택

| 구분 | 사용 |
|---|---|
| 정적 사이트 | [Jekyll](https://jekyllrb.com/) + [GitHub Pages](https://pages.github.com/) |
| 테마 | [Minimal Mistakes](https://github.com/mmistakes/minimal-mistakes) (`remote_theme`) 위에 자체 디자인 시스템을 덮어씀 |
| 서체 | [Pretendard](https://github.com/orioncactus/pretendard), [JetBrains Mono](https://www.jetbrains.com/lp/mono/) |
| 다이어그램 | [Mermaid](https://mermaid.js.org/) |
| 댓글 | [utterances](https://utteranc.es/) (GitHub Issues 기반) |
| 위젯 | [visitor-badge](https://visitor-badge.laobi.icu/), [skillicons](https://skillicons.dev/), [streak-stats](https://github.com/DenverCoder1/github-readme-streak-stats), [ghchart](https://ghchart.rshah.org/) |

<br>

## 폴더 구조

```
my-blog/
├── index.md                  # 홈
├── cloud.md                  # Cloud 섹션
├── Database.md               # Database 섹션
├── Projects.md               # Projects 섹션
├── _config.yml               # 사이트 설정 (테마, 시간대, 댓글, 공개 제외 파일)
│
├── _posts/
│   ├── Cloud/학습노트/       # 일차별 학습노트 (type: daily)
│   ├── Cloud/문제풀이/       # 문제 풀이 devlog (type: practice) → Database 페이지에 표시
│   └── Projects/             # 모듈 결과물 + 연동기
│
├── _data/
│   ├── modules.yml           # 모듈 번호 → 이름
│   ├── module_topics.yml     # 모듈 번호 → 팀 프로젝트 주제 한 줄
│   ├── holidays.yml          # N일차 계산에서 뺄 공휴일
│   ├── database_links.yml    # Database 자료 목록 (문제 · 게임 · 아티팩트 …)
│   ├── database_sections.yml # Database 섹션 순서 · 아이콘 · 색
│   ├── skills.yml            # 태그 → 기술 스택 아이콘 매핑
│   ├── tag_rules.yml         # 자주 쓴 태그 순위에서 뺄 분류성 태그
│   ├── module_schedule.yml   # (선택) 모듈 시작 · 종료일
│   ├── now.yml               # 홈 🔥 상태 문구
│   └── navigation.yml        # 상단 메뉴
│
├── _includes/
│   ├── head/custom.html      # 서체 · 디자인 CSS 연결
│   ├── footer/custom.html    # 콜아웃 · 코드 복사 · Mermaid 등 자동 기능 스크립트
│   ├── post_pagination.html  # 이전 / 다음 글 규칙
│   └── toc.html              # 목차 (## 부터)
│
├── assets/
│   ├── css/tokens.css        # 디자인 토큰 (색 · 글꼴 · 간격) — 유일한 값 저장소
│   ├── css/site.css          # 컴포넌트 스타일
│   ├── js/lunr/              # 검색 데이터 · 검색 엔진 (테마 파일을 덮어씀)
│   └── images/               # 프로필, 링크 미리보기 이미지
│
├── DESIGN.md                 # 디자인 시스템 문서
├── CLAUDE.md                 # AI Agent 글쓰기 · 작업 규칙
├── .claude/skills/           # Claude Code 스킬 8개 (/learn, /note, /practice, /project, /series, /resource, /module, /design)
└── .claude/agents/           # post-checker(글), design-guard(디자인) 검사 에이전트
```

<br>

## 글 쓰는 법

파일 이름은 `YYYY-MM-DD-영문-제목.md`, 위치는 `_posts/` 아래예요. 디자인이 읽는 front matter 값은 아래와 같아요.

| 글 종류 | 필수 | 선택 |
|---|---|---|
| Cloud 학습노트 | `categories: [Cloud]` `type: daily` `module: N` `summary` `excerpt` | `tags` (달력 칸에 앞 2개 표시) |
| Cloud 문제풀이 | `type: practice` `module: N` `topic` `level_order` | 제목을 `Lv1 · 제목`으로 쓰면 레벨 라벨이 자동 분리 |
| Projects 결과물 | `categories: [Projects]` `module: N` (type 없음) | `project_name` `banner_emoji` `live_url` `tags` |
| Projects 연동기 | `type: practice` `module: N` `topic` `level_order` | `tags` |

학습노트 예시:

```yaml
---
title: "21일차"
summary: "오늘 배운 것 한 줄. Cloud 달력 칸에 크게 보여요."
excerpt: "오늘 배운 것을 한두 문장으로. 목록과 달력 칸에 이 문장이 보여요."
layout: single
categories: [Cloud]
type: daily
module: 1
date: 2026-09-23
tags: [Git, Pull Request]
comments: true
toc: true
toc_sticky: true
mermaid: true
---
```

- 글 안에 `<style>`이나 글자 크기 조절 코드는 넣지 않아요. 모든 글이 같은 크기로 읽혀야 해요.
- 글 맨 위 `# 부제목`은 목차에서 빠지고, `##`부터 목차가 돼요.
- 글 구조는 STAR(상황 → 과제 → 행동 → 결과) 기법을 따르고, 끝에 "더 학습하면 좋은 개념"과 "참고 자료"를 붙여요. 자세한 규칙은 [`CLAUDE.md`](CLAUDE.md)에 있어요.

<br>

## 데이터 파일로 관리하는 것들

페이지 파일을 고치지 않고 `_data/`의 YAML만 수정하면 반영돼요.

| 하고 싶은 것 | 고칠 파일 |
|---|---|
| 모듈 이름 바꾸기 | `modules.yml` |
| 공휴일 추가 (N일차 계산) | `holidays.yml` |
| Database에 자료 추가 | `database_links.yml`에 `category` `title` `url`(또는 `file`) `description` |
| 문제에 풀이 글 연결 | `database_links.yml`의 문제 항목 `topics`에 풀이 글의 `topic` 값 추가 |
| Database에 새 섹션 추가 | `database_links.yml`에 새 `category`를 쓰고, `database_sections.yml`에 `name` `emoji` `tone` `desc` 한 줄 |
| 기술 스택 아이콘 추가 | `skills.yml`에 skillicons `id`와 태그 `aliases` (그 태그가 붙은 글 수 순으로 최대 5개) |
| 자주 쓴 태그에서 빼기 | `tag_rules.yml`의 `hidden_in_ranking` |
| 모듈 진척 막대를 날짜로 채우기 | `module_schedule.yml`에 `start` `end` |
| 홈 🔥 상태 문구 바꾸기 | `now.yml`의 `status` |

<br>

## 디자인 시스템

**"Terminal Log"** 콘셉트예요. 부트캠프 기록을 터미널 작업 로그처럼 보여줘요. `$` 프롬프트, `## 제목`, `[done]`, `./cloud`, `ls -l` 목록, `█░` 진행 막대 같은 터미널 문법을 쓰고, 이모지 아이콘·빛 번짐·둥근 알약 같은 꾸밈은 쓰지 않아요. 다크·라이트 두 테마를 상단바 버튼으로 모든 페이지에서 바꿀 수 있어요.

- 메뉴·제목·숫자는 고정폭(JetBrains Mono), 게시글 본문은 Pretendard로 읽기 편하게 유지해요.
- **모든 색 · 글꼴 · 간격은 `assets/css/tokens.css`에만** 있어요(다크·라이트 두 벌). `site.css`와 페이지 파일은 `var(--...)`만 써요.
- 포인트 색: 프롬프트 초록 `#7EE787` · 카테고리 Cloud 시안 `#79C0FF` · Database 마젠타 `#F778BA` · Projects 앰버 `#E3B341` (다크 기준)

컴포넌트 목록, 페이지 구조, 체크리스트는 [`DESIGN.md`](DESIGN.md)에 정리되어 있어요.

<br>

## 로컬에서 실행하기

[Ruby](https://www.ruby-lang.org/)와 Bundler가 필요해요.

```bash
bundle install
bundle exec jekyll serve
```

브라우저에서 `http://localhost:4000/my-blog/`로 열면 돼요. `main` 브랜치에 푸시하면 GitHub Pages가 1~2분 안에 자동으로 배포해요.

<br>

## AI Agent와 함께 쓰기

이 저장소는 [Claude Code](https://docs.claude.com/en/docs/claude-code/overview)와 함께 쓰도록 구성되어 있어요.

| 파일 | 역할 |
|---|---|
| [`CLAUDE.md`](CLAUDE.md) | 글 구조, 마크다운 규칙, 게시 규칙, 디자인 규칙 |
| [`DESIGN.md`](DESIGN.md) | 디자인 토큰과 컴포넌트, 페이지 구조 |
| `/learn` | 새로 배우는 것을 질문으로 한 걸음씩 |
| `/note` | 배운 것을 일차 학습노트로 정리해서 올리기 |
| `/practice <링크>` | 문제를 읽고 회고형 devlog로 정리 + Database 문제 카드에 연결 |
| `/project` | 모듈이 끝날 때 결과물 회고 |
| `/series` | 결과물의 연동기 한 편 |
| `/resource <링크>` | 게임·아티팩트 등 자료를 Database에 추가 |
| `/module` | 모듈 시작·종료 때 홈 문구·일정 정리 |
| `/design <요청>` | 화면·UI 디자인 수정 (다크·라이트 함께) |
| `post-checker` 에이전트 | 커밋 전에 글 규칙을 검사 (파일은 고치지 않음) |
| `design-guard` 에이전트 | 디자인 변경을 DESIGN.md 규칙으로 검사 (파일은 고치지 않음) |

<br>

---

© 2026 김예린 · [GitHub](https://github.com/paaaraaaeaaa)
