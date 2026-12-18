---
layout: single
title: 학습 노트
author_profile: true
classes: home-page
home_side: true
---

{%- comment -%}
  홈. "지금 → 최근 → 전체" 순서로 읽힌다. 스타일은 assets/css/site.css "10. 홈", JS는 footer/custom.html
  (학습 기록 격자 [data-log], 아카이브 탭 [data-split], last login).
  순서: 소개(+ 지금 한 줄) → 학습 여정(모듈 트랙 + 최근 4주 기록) → 최근 기록 3편 → 아카이브(폴더 탭 + 선 그림 + 폴더 지도).
  기술 스택·태그·용어집, Portfolio·GitHub·방명록 링크는 왼쪽 프로필(_includes/sidebar-custom.html).
{%- endcomment -%}

{%- comment -%}
  모듈 상태: 완료 = Projects 결과물 글이 있는 모듈 / 진행 중 = 학습노트가 있고 결과물이 아직 없는 첫 모듈.
  모듈 트랙(학습 여정)은 아래 "모듈 트랙"에서 그린다.
{%- endcomment -%}
{%- assign mp_proj = site.categories.Projects | where_exp: "p", "p.type == nil" -%}
{%- assign mp_daily = site.categories.Cloud | where_exp: "p", "p.type != 'practice'" | where_exp: "p", "p.module" -%}
{%- assign mp_done = 0 -%}{%- assign mp_current = 0 -%}
{%- assign mp_status = "" | split: "," -%}
{%- for i in (1..5) -%}
{%- assign has_proj = mp_proj | where_exp: "p", "p.module == i" | size -%}
{%- assign notes = mp_daily | where_exp: "p", "p.module == i" | size -%}
{%- assign st = "upcoming" -%}
{%- if has_proj > 0 -%}{%- assign st = "done" -%}{%- assign mp_done = mp_done | plus: 1 -%}
{%- elsif mp_current == 0 and notes > 0 -%}{%- assign st = "current" -%}{%- assign mp_current = i -%}{%- endif -%}
{%- assign mp_status = mp_status | push: st -%}
{%- endfor -%}

{% comment %}
"N일차"는 첫 학습노트 날(2026-08-27)을 1일차로 두고, 주말 + 한국 공휴일(_data/holidays.yml)을 제외한 평일만 세서 계산.
(8/26은 부트캠프 출발일이라 궤적·진행률에는 포함하지만 일차에는 세지 않는다)
반면 "총 일수"와 진행률(%)은 전체 기간의 달력 날짜 그대로(오늘까지 지난 날짜 비율)로 계산.
{% endcomment %}
{% assign start_ts = "2026-08-26" | date: "%s" | plus: 0 %}
{% assign end_ts = "2027-02-16" | date: "%s" | plus: 0 %}
{% assign today_ts = site.time | date: "%s" | plus: 0 %}
{% assign total_calendar_days = end_ts | minus: start_ts | divided_by: 86400 %}

{% assign day_start_ts = "2026-08-27" | date: "%s" | plus: 0 %}
{% assign day_number = 0 %}
{% for i in (0..total_calendar_days) %}
  {% assign offset_sec = i | times: 86400 %}
  {% assign cur_ts = day_start_ts | plus: offset_sec %}
  {% if cur_ts > today_ts %}{% break %}{% endif %}
  {% assign cur_wday = cur_ts | date: "%w" %}
  {% assign cur_date_str = cur_ts | date: "%Y-%m-%d" %}
  {% assign is_workday = true %}
  {% if cur_wday == "0" or cur_wday == "6" %}{% assign is_workday = false %}{% endif %}
  {% if site.data.holidays contains cur_date_str %}{% assign is_workday = false %}{% endif %}
  {% if is_workday %}
    {% assign day_number = day_number | plus: 1 %}
  {% endif %}
{% endfor %}

{% assign calendar_elapsed = today_ts | minus: start_ts | divided_by: 86400 | plus: 1 %}
{% assign percent = calendar_elapsed | times: 100 | divided_by: total_calendar_days %}
{% if percent > 100 %}{% assign percent = 100 %}{% endif %}
{% if percent < 0 %}{% assign percent = 0 %}{% endif %}

{% assign remaining_days = total_calendar_days | minus: calendar_elapsed %}
{% if remaining_days < 0 %}{% assign remaining_days = 0 %}{% endif %}
{% assign span_sec = end_ts | minus: start_ts %}

{%- comment -%} 최근 4주 기록(월~금 × 4줄): 빌드 시점 기준. 학습노트가 있는 날은 채운 칸 = 그날 노트 링크. 맨 아래 줄이 이번 주 {%- endcomment -%}
{%- assign today_u = site.time | date: "%u" | plus: 0 -%}
{%- assign today_str = site.time | date: "%Y-%m-%d" -%}
{%- assign back = today_u | minus: 1 | times: 86400 -%}
{%- assign week_mon = today_ts | minus: back -%}
{%- assign cloud_daily_all = site.categories.Cloud | where_exp: "p", "p.type != 'practice'" -%}
{%- assign week_hits = 0 -%}{%- assign log_hits = 0 -%}
{%- assign labels = "월,화,수,목,금" | split: "," -%}
{%- capture log_rows -%}
{%- for w in (0..3) -%}
{%- assign wback = 3 | minus: w | times: 604800 -%}
{%- assign wmon = week_mon | minus: wback -%}
<div class="log__row"><span class="log__wk">{{ wmon | date: "%m.%d" }}</span>
{%- for d in (1..5) -%}
{%- assign off = d | minus: 1 | times: 86400 -%}
{%- assign cell = wmon | plus: off | date: "%Y-%m-%d" -%}
{%- assign hit = false -%}{%- assign hit_url = "" -%}{%- assign hit_n = 0 -%}{%- assign hit_titles = "" -%}
{%- for p in cloud_daily_all reversed -%}{%- assign pd = p.date | date: "%Y-%m-%d" -%}{%- if pd == cell -%}{%- if hit == false -%}{%- assign hit_url = p.url | relative_url -%}{%- endif -%}{%- assign hit = true -%}{%- assign hit_n = hit_n | plus: 1 -%}{%- assign hit_titles = hit_titles | append: " · " | append: p.title -%}{%- endif -%}{%- endfor -%}
{%- if hit -%}{%- assign log_hits = log_hits | plus: 1 -%}{%- if w == 3 -%}{%- assign week_hits = week_hits | plus: 1 -%}{%- endif -%}{%- endif -%}
{%- capture wdot_cls -%}wdot{% if hit %} is-on{% endif %}{% if cell == today_str %} is-today{% endif %}{% if site.data.holidays contains cell %} is-off{% endif %}{%- endcapture -%}
{%- capture wdot_title -%}{{ cell }} ({{ labels[forloop.index0] }}){% if hit %}{{ hit_titles }}{% elsif site.data.holidays contains cell %} 휴일{% endif %}{%- endcapture -%}
{%- if hit -%}<a class="{{ wdot_cls }}" href="{{ hit_url }}" title="{{ wdot_title }}" aria-label="{{ cell }} {{ labels[forloop.index0] }} 학습노트 {{ hit_n }}편{% if hit_n > 1 %}, 첫 글 보기{% endif %}">{% if hit_n > 1 %}{{ hit_n }}{% endif %}</a>{%- else -%}<span class="{{ wdot_cls }}" title="{{ wdot_title }}"></span>{%- endif -%}
{%- endfor -%}
</div>
{%- endfor -%}
{%- endcapture -%}
{%- comment -%} 보는 사람의 오늘 날짜로 JS가 4주 격자를 다시 그리기 위한 데이터(글 날짜→주소, 휴일) {%- endcomment -%}
{%- capture week_posts_json -%}[{%- for p in cloud_daily_all reversed -%}["{{ p.date | date: '%Y-%m-%d' }}","{{ p.url | relative_url }}","{{ p.title | escape }}"]{% unless forloop.last %},{% endunless %}{%- endfor -%}]{%- endcapture -%}
{%- capture week_off_json -%}[{%- for h in site.data.holidays -%}"{{ h }}"{% unless forloop.last %},{% endunless %}{%- endfor -%}]{%- endcapture -%}
<h1 class="visually-hidden">김예린의 학습 노트</h1>

{%- assign latest_note = cloud_daily_all | first -%}
{%- assign loop_practice = site.posts | where: "type", "practice" -%}
<section class="home-intro" aria-label="소개">
<div class="home-intro__text">
<p class="term__cmd home-intro__cmd">cat ~/README.md</p>
<p class="home-intro__lead">배우고, 직접 만들어보고, 해결한 과정을 기록합니다.</p>
<p class="home-intro__sub">174일 클라우드 부트캠프를 하루 단위로 정리하는 개인 기술 블로그입니다.</p>
<p class="home-intro__now"><span class="home-intro__mark" aria-hidden="true">●</span><span>{{ day_number }}일차</span>{%- if mp_current > 0 -%}{%- assign ck = mp_current | append: "" -%}<span>모듈 {{ mp_current }} {{ site.data.modules[ck] }}</span>{%- endif -%}{%- if latest_note -%}<a href="{{ latest_note.url | relative_url }}">최근 노트 · {{ latest_note.date | date: "%m.%d" }} {{ latest_note.title }} <span class="arr" aria-hidden="true">→</span></a>{%- endif -%}</p>
<p class="home-intro__meta"><span class="home-intro__status">{{ site.data.now.status | default: "공부 기록 중" }}</span><span data-last-login>last login: --</span></p>
<p class="home-intro__links"><a class="btn-line" href="https://paaaraaaeaaa.github.io/my-portfolio/" target="_blank" rel="noopener">./portfolio <span class="arr" aria-hidden="true">↗</span></a><a class="btn-line" href="https://github.com/paaaraaaeaaa" target="_blank" rel="noopener">github <span class="arr" aria-hidden="true">↗</span></a></p>
</div>
{%- comment -%} 기록 루프: 배우고(Cloud 노트) → 만들고(Projects 결과물) → 막힌 곳을 풀고(문제풀이·연동기) → 기록한다(전체 글). 숫자는 실제 글 수, 칸은 그 폴더로 간다 {%- endcomment -%}
<nav class="loop" aria-label="기록 루프">
<a class="loop__node loop__node--1 is-cloud" href="{{ '/cloud/' | relative_url }}"><span class="loop__key">LEARN</span><span class="loop__cmd">~/cloud</span><span class="loop__n"><b>{{ cloud_daily_all.size }}</b> notes</span></a>
<span class="loop__edge loop__edge--top" aria-hidden="true">→</span>
<a class="loop__node loop__node--2 is-projects" href="{{ '/projects/' | relative_url }}"><span class="loop__key">BUILD</span><span class="loop__cmd">~/projects</span><span class="loop__n"><b>{{ mp_proj.size }}</b> builds</span></a>
<span class="loop__edge loop__edge--left" aria-hidden="true">↑</span>
<span class="loop__core" aria-hidden="true">while learning</span>
<span class="loop__edge loop__edge--right" aria-hidden="true">↓</span>
<a class="loop__node loop__node--4" href="{{ '/tags/' | relative_url }}"><span class="loop__key">DOCUMENT</span><span class="loop__cmd">~/tags</span><span class="loop__n"><b>{{ site.posts.size }}</b> posts</span></a>
<span class="loop__edge loop__edge--bottom" aria-hidden="true">←</span>
<a class="loop__node loop__node--3 is-database" href="{{ '/database/#problems' | relative_url }}"><span class="loop__key">DEBUG</span><span class="loop__cmd">~/database</span><span class="loop__n"><b>{{ loop_practice.size }}</b> fixes</span></a>
</nav>
</section>

{%- comment -%}
  모듈 트랙: 시작~끝(174일)을 한 줄로, 모듈마다 날짜 길이만큼 칸을 나눈다. 칸 안은 지난 날짜만큼 채운다.
  모듈 시작일 = module_schedule.yml의 start → 없으면 앞 모듈 end 다음 날 → 그것도 없으면 남은 기간을 남은 모듈 수로 나눈다.
  ponytail: 앞 모듈의 일정이 비어 있고 뒤 모듈만 있으면 뒤 모듈 날짜를 무시한다. 일정은 /module 스킬이 앞에서부터 채운다.
{%- endcomment -%}
{%- assign tr_s = "" | split: "," -%}{%- assign tr_known_i = 0 -%}{%- assign tr_known = start_ts -%}{%- assign tr_prev_end = 0 -%}{%- assign tr_gap = false -%}
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}{%- assign sc = site.data.module_schedule[key] -%}
{%- assign s0 = -1 -%}
{%- if sc and sc.start -%}{%- assign s0 = sc.start | date: "%s" | plus: 0 -%}
{%- elsif i == 1 -%}{%- assign s0 = start_ts -%}
{%- elsif tr_prev_end > 0 -%}{%- assign s0 = tr_prev_end | plus: 86400 -%}{%- endif -%}
{%- if s0 >= 0 and tr_gap == false -%}{%- assign tr_known_i = i -%}{%- assign tr_known = s0 -%}{%- else -%}{%- assign tr_gap = true -%}{%- endif -%}
{%- assign tr_prev_end = 0 -%}{%- if sc and sc.end -%}{%- assign tr_prev_end = sc.end | date: "%s" | plus: 0 -%}{%- endif -%}
{%- assign tr_s = tr_s | push: s0 -%}
{%- endfor -%}
{%- assign tr_left = 6 | minus: tr_known_i -%}
{%- assign tr_step = end_ts | minus: tr_known | divided_by: tr_left -%}
{%- assign tr_starts = "" | split: "," -%}
{%- for i in (1..5) -%}
{%- if i <= tr_known_i -%}{%- assign v = tr_s[forloop.index0] -%}{%- else -%}{%- assign k = i | minus: tr_known_i -%}{%- assign v = k | times: tr_step | plus: tr_known -%}{%- endif -%}
{%- assign tr_starts = tr_starts | push: v -%}
{%- endfor -%}
{%- assign tr_starts = tr_starts | push: end_ts -%}
{%- capture tr_mods -%}
{%- assign tr_roadmap = "" -%}
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}{%- assign sc = site.data.module_schedule[key] -%}
{%- assign a0 = tr_starts[forloop.index0] -%}{%- assign a1 = tr_starts[forloop.index] -%}
{%- assign len = a1 | minus: a0 -%}{%- assign len_d = len | divided_by: 86400 -%}{%- if len_d < 1 -%}{%- assign len_d = 1 -%}{%- endif -%}
{%- assign fill = today_ts | minus: a0 | times: 100 | divided_by: len -%}
{%- if fill > 100 -%}{%- assign fill = 100 -%}{%- endif -%}{%- if fill < 0 -%}{%- assign fill = 0 -%}{%- endif -%}
{%- assign st = mp_status[forloop.index0] -%}
{%- assign notes = mp_daily | where_exp: "p", "p.module == i" | size -%}
{%- if st == "done" -%}{%- assign st_label = "완료" -%}{%- elsif st == "current" -%}{%- assign st_label = "진행 중" -%}{%- else -%}{%- assign st_label = "예정" -%}{%- endif -%}
{%- comment -%} 일정 파일에 없으면 트랙이 쓰는 시작일(M1 = 부트캠프 시작)을 쓰고, 끝은 마지막 모듈만 부트캠프 끝날로 채운다. 모르는 끝은 비워 둔다 {%- endcomment -%}
{%- capture dates -%}{%- if sc and sc.start and sc.end -%}{{ sc.start | date: "%m.%d" }}–{{ sc.end | date: "%m.%d" }}{%- else -%}{{ a0 | date: "%m.%d" }}–{% if i == 5 %}{{ end_ts | date: "%m.%d" }}{% endif %}{%- endif -%}{%- endcapture -%}
{%- capture detail -%}M{{ i }} {{ site.data.modules[key] }} · {{ dates }} · 노트 {{ notes }}편 · {{ st_label }}{%- endcapture -%}
{%- assign res = mp_proj | where_exp: "p", "p.module == i" | first -%}
<li class="track__mod is-{{ st }}" style="flex-grow: {{ len_d }};"><span class="track__seg"><span class="track__fill" style="width: {{ fill }}%;"></span></span><a class="track__key" href="{{ '/cloud/' | relative_url }}#m{{ i }}" tabindex="-1" title="{{ detail | escape }}">M{{ i }}{% if st == "current" %}<span class="track__name"> {{ site.data.modules[key] }}</span>{% endif %}</a></li>
{%- capture rm_row -%}<li class="roadmap__stop is-{{ st }}"><a class="roadmap__main" href="{{ '/cloud/' | relative_url }}#m{{ i }}"><span class="roadmap__st">{% if st == "done" %}[done]{% elsif st == "current" %}[running]{% else %}[todo]{% endif %}</span><span class="roadmap__name">M{{ i }} {{ site.data.modules[key] }}</span><span class="roadmap__meta">{{ dates }} · {{ notes }}편</span></a>{% if res %}<a class="roadmap__res" href="{{ res.url | relative_url }}">결과물 <span class="arr" aria-hidden="true">↗</span></a>{% endif %}</li>{%- endcapture -%}
{%- assign tr_roadmap = tr_roadmap | append: rm_row -%}
{%- endfor -%}
{%- endcapture -%}

<section class="home-sec" aria-labelledby="h-journey">
<div class="section-head"><h2 id="h-journey">학습 여정</h2><span class="section-head__aside">2026.08.26 → 2027.02.16</span></div>
<div class="journey">
<div class="journey__track track" data-track>
<p class="journey__label"><span>~/progress</span><b>{{ day_number }}일차 · {{ percent }}% · D-{{ remaining_days }}</b></p>
<div class="track__wrap">
<ol class="track__mods" aria-label="모듈 5개, {{ mp_done }}개 완료">{{ tr_mods }}</ol>
<span class="track__now" style="left: {{ percent }}%;" aria-hidden="true"></span>
</div>
<ol class="roadmap" aria-label="모듈 로드맵">{{ tr_roadmap }}</ol>
</div>
<div class="journey__log" data-log data-week-mon="{{ week_mon | date: '%Y-%m-%d' }}" data-week-posts='{{ week_posts_json }}' data-week-off='{{ week_off_json }}'>
<p class="journey__label"><span>~/log</span><b>최근 4주</b></p>
<div class="log" role="group" aria-label="최근 4주 학습 기록">
<div class="log__row log__row--head" aria-hidden="true"><span class="log__wk"></span>{% for l in labels %}<span>{{ l }}</span>{% endfor %}</div>
{{ log_rows }}
</div>
<p class="journey__count"><span>이번 주 <b data-log-week>{{ week_hits }}</b>/5</span><span>4주 <b data-log-total>{{ log_hits }}</b>/20</span><span>학습노트 <b>{{ cloud_daily_all.size }}</b>편</span></p>
</div>
</div>
<p class="journey__goal">goal · 하루도 빠짐없이 기록하고, 막혔던 부분은 반드시 다시 정리하기</p>
</section>

<section class="home-sec" aria-labelledby="h-recent">
<div class="section-head"><h2 id="h-recent">최근 기록</h2><span class="section-head__aside">git log -3</span></div>
{%- comment -%} 최근 3편: 날짜 | 종류(note·practice·project) | 제목 + 요약 한 줄 | 카테고리. 날짜·종류는 고정 칸이라 제목 시작선이 한 줄로 맞는다 {%- endcomment -%}
{% assign recent_posts = site.posts | slice: 0, 3 %}
{% if recent_posts.size > 0 %}
<ul class="row-list row-list--recent">
{% for post in recent_posts %}
{% assign cat = post.categories | first %}
{% assign cat_key = cat | downcase %}
{% if post.type == "practice" %}{% assign kind = "practice" %}{% elsif cat == "Projects" %}{% assign kind = "project" %}{% else %}{% assign kind = "note" %}{% endif %}
<li><a class="row is-{{ cat_key }}" href="{{ post.url | relative_url }}">
<span class="row__date">{{ post.date | date: "%Y.%m.%d" }}</span>
<span class="row__kind">{{ kind | upcase }}</span>
<span class="row__main"><span class="row__title">{{ post.title }}</span><span class="row__sub">{{ post.summary | default: post.excerpt | strip_html | strip_newlines | truncate: 100 }}</span></span>
<span class="row__aside"><span class="cat-label">{{ cat | default: "글" }}</span></span>
</a></li>
{% endfor %}
</ul>
{% else %}
<p class="empty-note">아직 작성된 글이 없습니다.</p>
{% endif %}
</section>

{% assign empty_array = "" | split: "," %}
{% assign cloud_all = site.categories.Cloud | default: empty_array %}
{% assign cloud_posts = cloud_all | where_exp: "p", "p.type != 'practice'" %}
{% assign proj_posts = site.categories.Projects | default: empty_array %}
{% assign db_items = site.data.database_links | default: empty_array %}
{% assign db_problems = db_items | where: "category", "문제" %}

<section class="home-sec" aria-labelledby="h-archive">
<div class="section-head"><h2 id="h-archive">아카이브</h2><span class="section-head__aside">ls -l ~/</span></div>
{%- comment -%}
  스플릿: 왼쪽 폴더 탭, 오른쪽 패널 = 선 그림 → 설명 → 폴더 지도(모듈별 노트 · 섹션별 자료 · 모듈별 결과물) → cd 링크.
  최근 글은 "최근 기록"이 맡으므로 여기서는 폴더의 구조를 보여준다. 탭은 페이지를 이동하지 않는다(JS [data-split])
{%- endcomment -%}
<div class="split" data-split>
<ul class="split__nav" role="tablist" aria-label="폴더">
<li role="presentation"><button type="button" class="split__item is-cloud is-on" id="tab-cloud" role="tab" aria-selected="true" aria-controls="pane-cloud" data-pane="cloud"><span class="split__idx" aria-hidden="true">01</span><span class="folder__name">~/cloud</span><span class="folder__count"><b>{{ cloud_posts.size }}</b> notes</span></button></li>
<li role="presentation"><button type="button" class="split__item is-database" id="tab-database" role="tab" aria-selected="false" aria-controls="pane-database" tabindex="-1" data-pane="database"><span class="split__idx" aria-hidden="true">02</span><span class="folder__name">~/database</span><span class="folder__count"><b>{{ db_items.size }}</b> items</span></button></li>
<li role="presentation"><button type="button" class="split__item is-projects" id="tab-projects" role="tab" aria-selected="false" aria-controls="pane-projects" tabindex="-1" data-pane="projects"><span class="split__idx" aria-hidden="true">03</span><span class="folder__name">~/projects</span><span class="folder__count"><b>{{ proj_posts.size }}</b> posts</span></button></li>
</ul>
<div class="split__panes">
<section class="split__pane is-cloud is-on" id="pane-cloud" role="tabpanel" aria-labelledby="tab-cloud" data-pane="cloud">
<svg class="split__art is-cloud is-on" data-pane="cloud" viewBox="0 0 240 96" preserveAspectRatio="xMinYMid meet" aria-hidden="true" focusable="false"><g class="art-base"><rect class="draw" x="8" y="28" width="44" height="40" rx="2" pathLength="1"/><path class="draw" d="M14 40H46M14 52H46" pathLength="1"/><path class="draw" d="M52 48H112M127 44L186 22M127 52L186 74" pathLength="1"/><rect class="draw" x="186" y="6" width="46" height="32" rx="2" pathLength="1"/><rect class="draw" x="186" y="58" width="46" height="32" rx="2" pathLength="1"/></g><g class="art-cat"><circle class="draw" cx="120" cy="48" r="8" pathLength="1"/><circle class="draw" cx="44" cy="60" r="2" pathLength="1"/><circle class="draw" cx="224" cy="22" r="2" pathLength="1"/><circle class="draw" cx="224" cy="74" r="2" pathLength="1"/></g></svg>
{%- assign cloud_prac = cloud_all | where: "type", "practice" -%}
<p class="folder__desc">클라우드 학습과 실습 기록 · 모듈별 일차 노트</p>
<p class="folder__stats"><span>노트 <b>{{ cloud_posts.size }}</b></span><span>문제풀이 <b>{{ cloud_prac.size }}</b></span><span>원본 코드 <b>{{ site.data.lecture_sources.size | default: 0 }}</b></span></p>
<ul class="folder__list">{% for i in (1..5) %}{% assign key = i | append: "" %}{% assign n = mp_daily | where_exp: "p", "p.module == i" | size %}<li{% if n == 0 %} class="is-empty"{% endif %}><a href="{{ '/cloud/' | relative_url }}"><span class="folder__date">M{{ i }}</span><span class="folder__title">{{ site.data.modules[key] }}</span><span class="folder__n">{{ n }}편</span></a></li>{% endfor %}</ul>
<a class="split__more" href="{{ '/cloud/' | relative_url }}">cd ~/cloud <span class="arr" aria-hidden="true">↗</span></a>
</section>
<section class="split__pane is-database" id="pane-database" role="tabpanel" aria-labelledby="tab-database" data-pane="database">
<svg class="split__art is-database" data-pane="database" viewBox="0 0 240 96" preserveAspectRatio="xMinYMid meet" aria-hidden="true" focusable="false"><g class="art-base"><rect class="draw" x="8" y="8" width="70" height="80" rx="2" pathLength="1"/><path class="draw" d="M8 24H78M8 40H78M8 56H78M8 72H78" pathLength="1"/><rect class="draw" x="150" y="6" width="82" height="32" rx="2" pathLength="1"/><path class="draw" d="M150 18H232" pathLength="1"/><rect class="draw" x="150" y="58" width="82" height="32" rx="2" pathLength="1"/><path class="draw" d="M150 70H232" pathLength="1"/></g><g class="art-cat"><path class="draw" d="M78 32H110V22H150M110 32V74H150" pathLength="1"/><circle class="draw" cx="16" cy="32" r="2" pathLength="1"/><circle class="draw" cx="16" cy="48" r="2" pathLength="1"/></g></svg>
<p class="folder__desc">문제 풀이와 학습 자료 모음</p>
<p class="folder__stats"><span>문제 <b>{{ db_problems.size }}</b></span><span>자료 <b>{{ db_items.size | minus: db_problems.size }}</b></span><span>분류 <b>{{ site.data.database_sections.size }}</b></span></p>
<ul class="folder__list">{% for def in site.data.database_sections %}{% if def.name == "문제" %}{% assign n = db_problems.size %}{% assign href = '/database/#problems' %}{% assign nm = "문제와 풀이" %}{% else %}{% assign n = db_items | where: "category", def.name | size %}{% capture href %}/database/#sec-{{ forloop.index }}{% endcapture %}{% assign nm = def.name %}{% endif %}{% if n > 0 %}<li><a href="{{ href | relative_url }}"><span class="folder__date">{{ forloop.index | prepend: "0" }}</span><span class="folder__title">{{ nm }}</span><span class="folder__n">{{ n }}개</span></a></li>{% endif %}{% endfor %}</ul>
<a class="split__more" href="{{ '/database/' | relative_url }}">cd ~/database <span class="arr" aria-hidden="true">↗</span></a>
</section>
<section class="split__pane is-projects" id="pane-projects" role="tabpanel" aria-labelledby="tab-projects" data-pane="projects">
<svg class="split__art is-projects" data-pane="projects" viewBox="0 0 240 96" preserveAspectRatio="xMinYMid meet" aria-hidden="true" focusable="false"><g class="art-base"><path class="draw" d="M8 64H216" pathLength="1"/><circle class="draw" cx="24" cy="64" r="4" pathLength="1"/><circle class="draw" cx="96" cy="28" r="4" pathLength="1"/><circle class="draw" cx="124" cy="28" r="4" pathLength="1"/></g><g class="art-cat"><path class="draw" d="M40 64C60 64 60 28 80 28H140C160 28 160 64 176 64" pathLength="1"/><circle class="draw" cx="176" cy="64" r="6" pathLength="1"/><path class="draw" d="M216 56L230 64L216 72" pathLength="1"/></g></svg>
{%- assign proj_series = proj_posts | where: "type", "practice" -%}
<p class="folder__desc">실제 프로젝트 개발과 회고 · 모듈별 결과물</p>
<p class="folder__stats"><span>결과물 <b>{{ mp_proj.size }}</b></span><span>연동기 <b>{{ proj_series.size }}</b></span></p>
<ul class="folder__list">{% assign proj_results = mp_proj | sort: "module" %}{% for p in proj_results %}<li><a href="{{ p.url | relative_url }}"><span class="folder__date">M{{ p.module }}</span><span class="folder__title">{{ p.project_name | default: p.title }}</span><span class="folder__n">{{ p.date | date: "%m.%d" }}</span></a></li>{% endfor %}</ul>
<a class="split__more" href="{{ '/projects/' | relative_url }}">cd ~/projects <span class="arr" aria-hidden="true">↗</span></a>
</section>
</div>
</div>
</section>
