---
name: project
description: 모듈이 끝날 때 팀 프로젝트 결과물 회고 글을 써서 Projects 페이지에 올린다. /project 라고 하면 실행한다.
---

# 모듈 결과물 회고 만들기

결과물 글을 올리면 Projects 페이지 목록에 최신순으로 나오고 **해당 모듈이 "다음 결과물"에서 빠지며**, 홈의 모듈 진척 막대도 한 칸 채운다.
모듈마다 하나만 쓴다(총 5개).

## 순서

1. 먼저 물어본다 — 한 번에 하나씩, 이미 답한 건 다시 묻지 않는다.
   - "몇 번 모듈 결과물이에요? 서비스 이름이 뭐예요?"
   - "라이브 주소나 저장소 링크가 있어요?"
   - "팀에서 맡은 몫과 가장 크게 막혔던 지점 하나만 알려줄래요?"
   - "내 역할, 팀 인원, 기간(시작일 ~ 종료일), 주요 기술 서너 개는요?"
   - "서비스 화면 사진이 있어요?" 있으면 가로 1600×1000(16:10) webp로 `assets/images/projects/<영문-서비스명>.webp`에 둔다. 없으면 `thumb` 줄을 뺀다(사진 없이 글만 보인다). 답하지 않은 항목은 지어내지 말고 그 줄을 뺀다. 받은 화면은 본문에도 1장 이상 넣는다.
2. 같은 `module`의 결과물 글(`categories: [Projects]`, `type` 없음)이 이미 있으면 새로 쓰지 말고 그 글을 고칠지 묻는다.
3. `_posts/Projects/YYYY-MM-DD-<영문-서비스명>.md` 로 만든다.
4. 본문은 `AGENTS.md` 6장 STAR 템플릿을 따르고, 맨 위에 프로젝트 소개 박스를 둔다(스타일은 `site.css`에 이미 있음, 새로 만들지 않는다).

   ```html
   <div class="project-hero">
     <div class="project-hero__icon">🧭</div>
     <div class="project-hero__body">
       <p class="project-hero__title">서비스명 — 한 줄 소개</p>
       <p class="project-hero__desc">무엇을 하는 서비스인지 두 문장.</p>
       <p class="project-hero__meta"><span>👥 팀원</span><span>📅 기간</span></p>
       <div class="project-hero__links">
         <a class="project-hero__link" href="라이브주소" target="_blank" rel="noopener">🔗 라이브 사이트</a>
         <a class="project-hero__link project-hero__link--ghost" href="저장소주소" target="_blank" rel="noopener">GitHub</a>
       </div>
     </div>
   </div>
   ```
5. 연동 과정 중 따로 깊게 쓸 만한 게 있으면 "연동기 시리즈로 따로 쓸까요? (`/series`)"라고 제안만 한다.
6. `post-checker` 에이전트로 검사하고 나에게 보여준다. 내가 좋다고 하기 전에는 커밋하지 마.
7. 내가 확인하면 커밋하고 push 한다. 커밋 메시지: `project: 모듈 N 결과물 — <project_name>`
8. push 후 "다음 모듈을 시작할 때 `/module`로 홈 상태 문구와 일정을 바꿔 주세요"라고 알려준다.

## 앞머리

```yaml
---
title: "<문제 중심 제목 — 예: 다 같이 가는 여행, 동선은 왜 매번 각자 짜야 할까>"
excerpt: "<검색·미리보기에 보일 한두 문장>"
layout: single
categories: [Projects]
module: 1
project_name: "<짧은 서비스 이름>"
tagline: "<무엇을 만들었는지 한 줄 — 예: 소규모 정비소 직원용 예약·고객 관리 CRM>"
role: "<내 역할 — 예: PM · 백엔드>"
period: "<YYYY.MM.DD ~ MM.DD>"
team: 5   # 숫자만. 화면에 "(5인 팀)"으로 붙는다
stack: [기술1, 기술2, 기술3]   # 서너 개
thumb: "/assets/images/projects/<영문-서비스명>.webp"
banner_emoji: "🧭"
live_url: "https://..."
repo_url: "https://github.com/..."
date: YYYY-MM-DD
tags: [태그1, 태그2, 태그3, 태그4]
comments: true
toc: true
toc_sticky: true
mermaid: true
---
```

- `project_name`부터 `thumb`까지는 Projects 목록에 그대로 보인다. `live_url`·`repo_url`은 있는 것만 적으면 버튼이 붙는다.
- `type`은 **쓰지 않는다.** (`type: practice`는 연동기 글)
- `banner_gradient`는 더 이상 쓰지 않는다.
