---
layout: single
title: 학습 노트
author_profile: true
classes: home-page
home_side: true
---

{%- comment -%}
  홈 = 벤토 대시보드. 스타일은 assets/css/site.css "10. 홈 — 벤토 대시보드", 모션은 "모션" 섹션, JS는 footer/custom.html "홈 카운트업".
  순서: 대시보드(통합 패널 + progress) → 최근 글 행 3개 → 둘러보기 스플릿(폴더 이름 + 패널) → GitHub 잔디(벤토 2칸)
{%- endcomment -%}

{%- comment -%}
  수료까지 모듈 진척: 완료 = Projects 결과물 글이 있는 모듈 / 진행 중 = 학습노트가 있고 결과물이 아직 없는 첫 모듈.
  진행 중 막대는 _data/module_schedule.yml에 날짜가 있으면 그 비율만큼, 없으면 빗금으로 표시.
{%- endcomment -%}
{%- assign mp_proj = site.categories.Projects | where_exp: "p", "p.type == nil" -%}
{%- assign mp_daily = site.categories.Cloud | where_exp: "p", "p.type != 'practice'" | where_exp: "p", "p.module" -%}
{%- assign mp_done = 0 -%}{%- assign mp_current = 0 -%}{%- assign mp_now = site.time | date: "%s" | plus: 0 -%}
{%- capture mp_bars -%}
{%- for i in (1..6) -%}
{%- assign key = i | append: "" -%}
{%- assign has_proj = mp_proj | where_exp: "p", "p.module == i" | size -%}
{%- assign notes = mp_daily | where_exp: "p", "p.module == i" | size -%}
{%- assign fill = 0 -%}{%- assign st = "upcoming" -%}{%- assign st_label = "예정" -%}
{%- if has_proj > 0 -%}
{%- assign st = "done" -%}{%- assign st_label = "완료" -%}{%- assign fill = 100 -%}{%- assign mp_done = mp_done | plus: 1 -%}
{%- elsif mp_current == 0 and notes > 0 -%}
{%- assign st = "current" -%}{%- assign st_label = "진행 중" -%}{%- assign mp_current = i -%}
{%- assign sched = site.data.module_schedule[key] -%}
{%- if sched and sched.start and sched.end -%}
{%- assign s0 = sched.start | date: "%s" | plus: 0 -%}{%- assign s1 = sched.end | date: "%s" | plus: 0 -%}
{%- assign span = s1 | minus: s0 -%}{%- assign fill = mp_now | minus: s0 | times: 100 | divided_by: span -%}
{%- if fill > 100 -%}{%- assign fill = 100 -%}{%- endif -%}{%- if fill < 0 -%}{%- assign fill = 0 -%}{%- endif -%}
{%- else -%}{%- assign fill = -1 -%}{%- endif -%}
{%- endif -%}
<span class="mbar is-{{ st }}" title="모듈 {{ i }} · {{ site.data.modules[key] }} · {{ st_label }}"><span class="mbar__track">{%- if fill == -1 -%}<span class="mbar__fill mbar__fill--hatch"></span>{%- elsif fill > 0 -%}<span class="mbar__fill" style="width: {{ fill }}%;"></span>{%- endif -%}</span><span class="mbar__n">{{ i }}</span></span>
{%- endfor -%}
{%- endcapture -%}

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

{%- comment -%} 이번 주 기록: 빌드 시점 기준 이번 주 월~금에 학습노트가 있으면 채운 점 {%- endcomment -%}
{%- assign today_u = site.time | date: "%u" | plus: 0 -%}
{%- assign today_str = site.time | date: "%Y-%m-%d" -%}
{%- assign back = today_u | minus: 1 | times: 86400 -%}
{%- assign week_mon = today_ts | minus: back -%}
{%- assign cloud_daily_all = site.categories.Cloud | where_exp: "p", "p.type != 'practice'" -%}
{%- assign week_hits = 0 -%}
{%- capture week_dots -%}
{%- assign labels = "월,화,수,목,금" | split: "," -%}
{%- for d in (1..5) -%}
{%- assign off = d | minus: 1 | times: 86400 -%}
{%- assign cell = week_mon | plus: off | date: "%Y-%m-%d" -%}
{%- assign hit = false -%}{%- assign hit_url = "" -%}
{%- for p in cloud_daily_all -%}{%- assign pd = p.date | date: "%Y-%m-%d" -%}{%- if pd == cell and hit == false -%}{%- assign hit = true -%}{%- assign hit_url = p.url | relative_url -%}{%- endif -%}{%- endfor -%}
{%- if hit -%}{%- assign week_hits = week_hits | plus: 1 -%}{%- endif -%}
{%- capture wdot_cls -%}wdot{% if hit %} is-on{% endif %}{% if cell == today_str %} is-today{% endif %}{% if site.data.holidays contains cell %} is-off{% endif %}{%- endcapture -%}
{%- capture wdot_title -%}{{ cell }}{% if hit %} 기록함{% elsif site.data.holidays contains cell %} 휴일{% endif %}{%- endcapture -%}
{%- if hit -%}<a class="{{ wdot_cls }}" href="{{ hit_url }}" title="{{ wdot_title }}" aria-label="{{ labels[forloop.index0] }} {{ cell }} 학습노트 보기">{{ labels[forloop.index0] }}</a>{%- else -%}<span class="{{ wdot_cls }}" title="{{ wdot_title }}">{{ labels[forloop.index0] }}</span>{%- endif -%}
{%- endfor -%}
{%- endcapture -%}
{%- comment -%} 보는 사람의 오늘 날짜로 JS가 이번 주 점을 다시 그리기 위한 데이터(글 날짜→주소, 휴일) {%- endcomment -%}
{%- capture week_posts_json -%}[{%- for p in cloud_daily_all -%}["{{ p.date | date: '%Y-%m-%d' }}","{{ p.url | relative_url }}"]{% unless forloop.last %},{% endunless %}{%- endfor -%}]{%- endcapture -%}
{%- capture week_off_json -%}[{%- for h in site.data.holidays -%}"{{ h }}"{% unless forloop.last %},{% endunless %}{%- endfor -%}]{%- endcapture -%}
<h1 class="visually-hidden">김예린의 학습 노트</h1>

{%- comment -%}
  위쪽 대시보드: 왼쪽 통합 패널(.dash: README 위 / modules · this-week 아래, 안쪽 1px 선으로만 나눔) + 오른쪽 에메랄드 progress.
  README 뒤에는 마우스를 따라 물드는 점 격자(canvas[data-dots]). 큰 숫자·헤드라인은 .mask-up으로 아래 선에서 솟아오른다.
  숫자 [data-count]는 0부터 카운트업(JS). 1023px 이하 1열.
{%- endcomment -%}
<div class="home-ch home-ch--top">
<div class="bento bento--top">
<div class="bento__card dash" style="--i: 0">
<section class="dash__cell dash__cell--readme" aria-label="소개">
<canvas class="dots" data-dots aria-hidden="true"></canvas>
<p class="term__cmd bento__cmd">cat ~/README.md</p>
<p class="bento__lead"><span class="mask-up">174일 부트캠프를 하루 단위로 기록합니다.</span> <span class="mask-up" style="--d: 1">배운 것과 막혔던 곳, 다시 정리한 내용을 모았습니다.</span></p>
<p class="bento__meta"><span class="bento__status"><span class="bento__dot" aria-hidden="true"></span>{{ site.data.now.status | default: "공부 기록 중" }}</span><span data-last-login>last login: --</span></p>
</section>
<section class="dash__cell dash__cell--modules" aria-label="모듈 진척">
<p class="bento__label bento__label--split"><span>~/modules</span><b><span data-count="{{ mp_done }}">{{ mp_done }}</span> / 6 완료</b></p>
<div class="dash__body">
<a class="mbars" href="{{ '/projects/' | relative_url }}" aria-label="모듈 진척 6개 중 {{ mp_done }}개 완료, Projects로 이동">{{ mp_bars }}</a>
{%- if mp_current > 0 -%}{%- assign ck = mp_current | append: "" -%}<p class="bento__note">지금 모듈 {{ mp_current }} · {{ site.data.modules[ck] }}</p>{%- else -%}{%- assign nk = mp_done | plus: 1 | append: "" -%}{%- if mp_done < 6 -%}<p class="bento__note">다음 모듈 {{ nk }} · {{ site.data.modules[nk] }}</p>{%- endif -%}{%- endif -%}
</div>
<ol class="dash__more" aria-label="모듈 목록">{% for i in (1..6) %}{% assign key = i | append: "" %}<li><b>{{ i }}</b> {{ site.data.modules[key] }}</li>{% endfor %}</ol>
</section>
<section class="dash__cell dash__cell--week" aria-label="이번 주 기록" tabindex="0">
<p class="bento__label">~/this-week</p>
<div class="dash__body">
<div class="week-strip" data-week-mon="{{ week_mon | date: '%Y-%m-%d' }}" data-week-posts='{{ week_posts_json }}' data-week-off='{{ week_off_json }}'><span class="week-strip__dots">{{ week_dots }}</span><span class="week-strip__count"><b>{{ week_hits }}</b>/5 days</span></div>
</div>
<p class="dash__more bento__note">goal · 하루도 빠짐없이 기록하고, 막혔던 부분은 반드시 다시 정리하기</p>
</section>
</div>

<section class="bento__card bento__card--progress" style="--i: 1" aria-label="부트캠프 진행률">
<p class="bento__label">~/progress</p>
<p class="bento__big"><span class="mask-up"><span class="bento__num" data-count="{{ day_number }}">{{ day_number }}</span><span class="bento__unit">일차</span></span></p>
<dl class="bento__kv">
<div><dt>elapsed</dt><dd><span data-count="{{ percent }}">{{ percent }}</span>%</dd></div>
<div><dt>remaining</dt><dd>D-<span data-count="{{ remaining_days }}">{{ remaining_days }}</span></dd></div>
</dl>
<div class="pbar bento__pbar" role="img" aria-label="전체 {{ total_calendar_days }}일 중 {{ percent }}% 진행"><span class="pbar__fill" style="width: {{ percent }}%;"></span></div>
<p class="bento__ends"><span title="start">2026.08.26</span><span title="end">2027.02.16</span></p>
</section>
</div>
</div>

{% assign empty_array = "" | split: "," %}
{% assign cloud_all = site.categories.Cloud | default: empty_array %}
{% assign cloud_posts = cloud_all | where_exp: "p", "p.type != 'practice'" %}
{% assign proj_posts = site.categories.Projects | default: empty_array %}
{% assign db_items = site.data.database_links | default: empty_array %}

{%- comment -%} 아래 세 챕터는 하나의 세로 타임라인(.feed): 왼쪽 1px 줄기 + 섹션 머리·최근 글마다 노드 점. 스크롤에 따라 줄기가 위에서부터 채워진다(JS [data-feed]) {%- endcomment -%}
<div class="feed" data-feed>
<span class="feed__fill" aria-hidden="true"></span>
<div class="home-sec home-ch">
<div class="section-head section-head--idx"><span class="sec-idx" aria-hidden="true">01</span><h2>최근에 쓴 글</h2><span class="section-head__aside">최근 3편</span></div>
{%- comment -%} 최근 글 3편: 날짜 | 제목 + 한 줄 | 카테고리 배지. 마우스를 따라 하이라이트 판이 미끄러진다(data-glide) {%- endcomment -%}
{% assign recent_posts = site.posts | slice: 0, 3 %}
{% if recent_posts.size > 0 %}
<ul class="row-list row-list--recent" data-glide>
{% for post in recent_posts %}
{% assign cat = post.categories | first %}
{% assign cat_key = cat | downcase %}
<li><a class="row is-{{ cat_key }}" href="{{ post.url | relative_url }}">
<span class="row__date">{{ post.date | date: "%Y.%m.%d" }}</span>
<span class="row__main"><span class="row__title">{{ post.title }}</span><span class="row__sub">{{ post.summary | default: post.excerpt | strip_html | strip_newlines | truncate: 100 }}</span></span>
<span class="row__aside"><span class="cat-label cat-label--tint">{{ cat | default: "글" }}</span></span>
</a></li>
{% endfor %}
</ul>
{% else %}
<p class="empty-note">아직 작성된 글이 없습니다.</p>
{% endif %}
</div>

<div class="home-sec home-ch">
<div class="section-head section-head--idx"><span class="sec-idx" aria-hidden="true">02</span><h2>둘러보기</h2><span class="section-head__aside">ls -l ~/</span></div>
{%- comment -%} 스플릿: 왼쪽 큰 폴더 이름 3개, 오른쪽은 고른 폴더의 최근 3개(탭: 마우스·클릭·방향키로 교체, 페이지 이동은 패널의 cd 링크, JS [data-split]) {%- endcomment -%}
{% assign db_recent = db_items | reverse %}
<div class="split" data-split>
<ul class="split__nav" role="tablist" aria-label="폴더">
<li role="presentation"><button type="button" class="split__item is-cloud is-on" id="tab-cloud" role="tab" aria-selected="true" aria-controls="pane-cloud" data-pane="cloud"><span class="split__idx" aria-hidden="true">01</span><span class="folder__name">~/cloud</span><span class="folder__count"><b>{{ cloud_posts.size }}</b> notes</span></button></li>
<li role="presentation"><button type="button" class="split__item is-database" id="tab-database" role="tab" aria-selected="false" aria-controls="pane-database" tabindex="-1" data-pane="database"><span class="split__idx" aria-hidden="true">02</span><span class="folder__name">~/database</span><span class="folder__count"><b>{{ db_items.size }}</b> items</span></button></li>
<li role="presentation"><button type="button" class="split__item is-projects" id="tab-projects" role="tab" aria-selected="false" aria-controls="pane-projects" tabindex="-1" data-pane="projects"><span class="split__idx" aria-hidden="true">03</span><span class="folder__name">~/projects</span><span class="folder__count"><b>{{ proj_posts.size }}</b> posts</span></button></li>
</ul>
<div class="split__panes">
<section class="split__pane is-cloud is-on" id="pane-cloud" role="tabpanel" aria-labelledby="tab-cloud" data-pane="cloud">
<p class="folder__desc">모듈별 일차 학습노트</p>
<ul class="folder__list" data-glide>{% for p in cloud_posts limit: 3 %}<li><a href="{{ p.url | relative_url }}"><span class="folder__date">{{ p.date | date: "%m.%d" }}</span><span class="folder__title">{{ p.title }}</span></a></li>{% endfor %}</ul>
<a class="split__more" href="{{ '/cloud/' | relative_url }}">cd ~/cloud <span class="arr" aria-hidden="true">↗</span></a>
</section>
<section class="split__pane is-database" id="pane-database" role="tabpanel" aria-labelledby="tab-database" data-pane="database">
<p class="folder__desc">문제와 풀이, 게임, 아티팩트</p>
<ul class="folder__list" data-glide>{% for d in db_recent limit: 3 %}<li><a href="{{ d.url | default: '/database/' | relative_url }}"{% if d.url %} target="_blank" rel="noopener"{% endif %}><span class="folder__date">{{ d.category | downcase | truncate: 6, "" }}</span><span class="folder__title">{{ d.title }}</span></a></li>{% endfor %}</ul>
<a class="split__more" href="{{ '/database/' | relative_url }}">cd ~/database <span class="arr" aria-hidden="true">↗</span></a>
</section>
<section class="split__pane is-projects" id="pane-projects" role="tabpanel" aria-labelledby="tab-projects" data-pane="projects">
<p class="folder__desc">모듈별 결과물과 연동기</p>
<ul class="folder__list" data-glide>{% for p in proj_posts limit: 3 %}<li><a href="{{ p.url | relative_url }}"><span class="folder__date">{{ p.date | date: "%m.%d" }}</span><span class="folder__title">{{ p.project_name | default: p.title }}</span></a></li>{% endfor %}</ul>
<a class="split__more" href="{{ '/projects/' | relative_url }}">cd ~/projects <span class="arr" aria-hidden="true">↗</span></a>
</section>
</div>
<div class="split__stage" aria-hidden="true">
<svg class="split__art is-cloud is-on" data-pane="cloud" viewBox="0 0 240 96" aria-hidden="true" focusable="false"><g class="art-base"><rect class="draw" x="8" y="28" width="44" height="40" rx="2" pathLength="1"/><path class="draw" d="M14 40H46M14 52H46" pathLength="1"/><path class="draw" d="M52 48H112M127 44L186 22M127 52L186 74" pathLength="1"/><rect class="draw" x="186" y="6" width="46" height="32" rx="2" pathLength="1"/><rect class="draw" x="186" y="58" width="46" height="32" rx="2" pathLength="1"/></g><g class="art-cat"><circle class="draw" cx="120" cy="48" r="8" pathLength="1"/><circle class="draw" cx="44" cy="60" r="2" pathLength="1"/><circle class="draw" cx="224" cy="22" r="2" pathLength="1"/><circle class="draw" cx="224" cy="74" r="2" pathLength="1"/></g></svg>
<svg class="split__art is-database" data-pane="database" viewBox="0 0 240 96" aria-hidden="true" focusable="false"><g class="art-base"><rect class="draw" x="8" y="8" width="70" height="80" rx="2" pathLength="1"/><path class="draw" d="M8 24H78M8 40H78M8 56H78M8 72H78" pathLength="1"/><rect class="draw" x="150" y="6" width="82" height="32" rx="2" pathLength="1"/><path class="draw" d="M150 18H232" pathLength="1"/><rect class="draw" x="150" y="58" width="82" height="32" rx="2" pathLength="1"/><path class="draw" d="M150 70H232" pathLength="1"/></g><g class="art-cat"><path class="draw" d="M78 32H110V22H150M110 32V74H150" pathLength="1"/><circle class="draw" cx="16" cy="32" r="2" pathLength="1"/><circle class="draw" cx="16" cy="48" r="2" pathLength="1"/></g></svg>
<svg class="split__art is-projects" data-pane="projects" viewBox="0 0 240 96" aria-hidden="true" focusable="false"><g class="art-base"><path class="draw" d="M8 64H216" pathLength="1"/><circle class="draw" cx="24" cy="64" r="4" pathLength="1"/><circle class="draw" cx="96" cy="28" r="4" pathLength="1"/><circle class="draw" cx="124" cy="28" r="4" pathLength="1"/></g><g class="art-cat"><path class="draw" d="M40 64C60 64 60 28 80 28H140C160 28 160 64 176 64" pathLength="1"/><circle class="draw" cx="176" cy="64" r="6" pathLength="1"/><path class="draw" d="M216 56L230 64L216 72" pathLength="1"/></g></svg>
</div>
</div>
</div>

<div class="home-sec home-ch">
<div class="section-head section-head--idx"><span class="sec-idx" aria-hidden="true">03</span><h2>GitHub 잔디</h2><span class="section-head__aside"><a href="https://github.com/paaaraaaeaaa" target="_blank" rel="noopener">github.com/paaaraaaeaaa <span class="arr" aria-hidden="true">↗</span></a></span></div>
{%- comment -%} 외부 이미지 두 개를 같은 벤토 카드 틀에 넣는다. 1024px 이상 streak 2칸 : contributions 4칸 {%- endcomment -%}
<div class="bento bento--gh">
<section class="bento__card gh-card gh-card--streak" aria-label="GitHub 연속 기여">
<p class="bento__label">~/streak</p>
<img src="https://streak-stats.demolab.com?user=paaaraaaeaaa&hide_border=true&background=00000000&stroke=30363D&ring=10B981&fire=E3B341&currStreakNum=E6EDF3&sideNums=E6EDF3&currStreakLabel=10B981&sideLabels=B4BEC8&dates=8B949E" data-src-light="https://streak-stats.demolab.com?user=paaaraaaeaaa&hide_border=true&background=00000000&stroke=D8DEE4&ring=0F766E&fire=9A6700&currStreakNum=1F2328&sideNums=1F2328&currStreakLabel=0F766E&sideLabels=3D444D&dates=57606A" alt="GitHub 연속 기여 통계" loading="lazy" />
</section>
<section class="bento__card gh-card gh-card--chart" aria-label="GitHub 기여 캘린더">
<p class="bento__label">~/contributions</p>
<div class="gh-panel__chart"><img src="https://ghchart.rshah.org/0F766E/paaaraaaeaaa" alt="GitHub 기여 캘린더" loading="lazy" /></div>
</section>
</div>
</div>
</div>
