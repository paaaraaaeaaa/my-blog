---
title: "Cloud"
layout: single
permalink: /cloud/
classes: section-page
---

{%- comment -%}
  Cloud = 모듈별 일차 학습노트 (type: daily).
  - 모듈 이름: _data/modules.yml (1~5)
  - 글 front matter의 module 값으로 모듈에 들어간다
  - 문제풀이(type: practice)는 Database 페이지에서 문제별로 모아 보여준다
  스타일: assets/css/site.css 11장
{%- endcomment -%}

{%- assign empty_array = "" | split: "," -%}
{%- assign cat_posts = site.categories.Cloud | default: empty_array -%}
{%- assign daily_posts = cat_posts | where_exp: "p", "p.type != 'practice'" | where_exp: "p", "p.module" -%}
{%- assign practice_posts = cat_posts | where_exp: "p", "p.type == 'practice'" -%}
{%- assign proj_main = site.categories.Projects | default: empty_array | where_exp: "p", "p.type == nil" -%}

{%- assign current = 1 -%}
{%- for p in daily_posts -%}{%- if p.module > current -%}{%- assign current = p.module -%}{%- endif -%}{%- endfor -%}

<header class="page-intro page-intro--art is-cloud">
<div class="page-intro__text">
<p class="term__cmd">cd ~/cloud</p>
<h1 class="page-intro__title">모듈별 학습 로그</h1>
<p class="page-intro__desc">부트캠프 5개 모듈을 하루 단위로 기록합니다.</p>
<p class="page-intro__stats"><span>학습노트 <b>{{ daily_posts.size }}</b>편</span><span>진행 모듈 <b>{{ current }}</b> / 5</span><span><a href="{{ '/database/' | relative_url }}#problems">문제풀이 {{ practice_posts.size }}편 →</a></span></p>
</div>
{% include folder-art.html key="cloud" %}
</header>

<div class="browse is-cloud" data-browse>
<div class="browse__nav" role="tablist" aria-label="모듈 선택" aria-orientation="vertical">
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign mod_posts = daily_posts | where_exp: "p", "p.module == i" -%}
{%- if i < current -%}{%- assign st = "done" -%}{%- elsif i == current -%}{%- assign st = "running" -%}{%- else -%}{%- assign st = "todo" -%}{%- endif -%}
<button type="button" class="split__item{% if i == current %} is-on{% endif %}" id="tab-m{{ i }}" data-tab="m{{ i }}" role="tab" aria-selected="{% if i == current %}true{% else %}false{% endif %}" aria-controls="panel-m{{ i }}"><span class="split__idx">M{{ i }}</span><span class="folder__name">{{ site.data.modules[key] | default: "미정" }}</span><span class="folder__count">[{{ st }}]{% if mod_posts.size > 0 %} {{ mod_posts.size }}편{% endif %}</span></button>
{%- endfor -%}
</div>
<div class="browse__main">
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign mod_posts = daily_posts | where_exp: "p", "p.module == i" | sort: "date" -%}
{%- assign mod_practice = practice_posts | where_exp: "p", "p.module == i" -%}
{%- assign mod_project = proj_main | where_exp: "p", "p.module == i" | first -%}
<section class="module-panel" id="panel-m{{ i }}" data-panel="m{{ i }}" role="tabpanel" tabindex="0" aria-labelledby="tab-m{{ i }}"{% if i != current %} hidden{% endif %}>
<h2 class="browse__title">{{ site.data.modules[key] | default: "미정" }}</h2>
{%- if mod_posts.size == 0 -%}
<p class="browse__facts">아직 시작 전입니다.</p>
{%- else -%}
<p class="browse__facts"><span>{{ mod_posts.first.date | date: "%-m.%-d" }} – {{ mod_posts.last.date | date: "%-m.%-d" }}</span>{% if mod_practice.size > 0 %}<a class="is-database" href="{{ '/database/' | relative_url }}#problems-m{{ i }}">문제풀이 {{ mod_practice.size }}편 <span class="arr" aria-hidden="true">↗</span></a>{% endif %}{% if mod_project %}<a class="is-projects" href="{{ '/projects/' | relative_url }}#m{{ i }}">{{ mod_project.project_name | default: "결과물" }} <span class="arr" aria-hidden="true">↗</span></a>{% endif %}</p>
{%- assign weeks = mod_posts | group_by_exp: "p", "p.date | date: '%G-%V'" -%}
{%- assign latest_url = mod_posts.last.url -%}
<div class="folds">
{%- comment -%} 첫 글의 주(월요일)부터 오늘이 속한 주까지 돈다. 글이 있는 주, 또는 프로젝트 기간(_data/project_periods.yml)이 걸린 주만 그린다 {%- endcomment -%}
{%- assign first_ts = mod_posts.first.date | date: "%s" | plus: 0 -%}
{%- assign first_back = mod_posts.first.date | date: "%u" | plus: 0 | minus: 1 | times: 86400 -%}
{%- assign first_mon = first_ts | minus: first_back -%}
{%- assign now_ts = site.time | date: "%s" | plus: 0 -%}
{%- assign limit_ts = mod_posts.last.date | date: "%s" | plus: 0 -%}
{%- if now_ts > limit_ts -%}{%- assign limit_ts = now_ts -%}{%- endif -%}
{%- assign n_weeks = limit_ts | minus: first_mon | divided_by: 604800 | plus: 1 -%}
{%- assign shown = 0 -%}
{%- for n in (0..80) -%}
{%- if n >= n_weeks -%}{%- break -%}{%- endif -%}
{%- assign mon_ts = n | times: 604800 | plus: first_mon -%}
{%- assign wk_key = mon_ts | date: "%G-%V" -%}
{%- assign w = weeks | where: "name", wk_key | first -%}
{%- assign proj_week = false -%}
{%- for d in (1..5) -%}{%- assign pd = d | minus: 1 | times: 86400 | plus: mon_ts | date: "%Y-%m-%d" -%}{%- for pp in site.data.project_periods -%}{%- if pp.module == i and pd >= pp.start and pd <= pp.end -%}{%- assign proj_week = true -%}{%- endif -%}{%- endfor -%}{%- endfor -%}
{%- if w or proj_week -%}
{%- assign shown = shown | plus: 1 -%}
{%- assign fri_ts = mon_ts | plus: 345600 -%}
{%- comment -%} 글이 없는 평일은 줄로 만들지 않고 끝에 한 줄(휴일 · 프로젝트 기간)로 모은다 {%- endcomment -%}
{%- assign note = "" -%}{%- assign pj_a = nil -%}{%- assign pj_b = nil -%}{%- assign has_latest = false -%}
{%- for p in w.items -%}{%- if p.url == latest_url -%}{%- assign has_latest = true -%}{%- endif -%}{%- endfor -%}
{%- for d in (1..5) -%}
{%- assign cell_off = d | minus: 1 | times: 86400 -%}
{%- assign cell_ts = mon_ts | plus: cell_off -%}
{%- assign cell_date = cell_ts | date: "%Y-%m-%d" -%}
{%- assign hit = nil -%}
{%- for p in w.items -%}{%- assign pd = p.date | date: "%Y-%m-%d" -%}{%- if pd == cell_date -%}{%- assign hit = p -%}{%- endif -%}{%- endfor -%}
{%- unless hit -%}
{%- if site.data.holidays contains cell_date -%}{%- capture note -%}{{ note }}<span>{{ cell_ts | date: "%-m.%-d" }} 휴일</span>{%- endcapture -%}
{%- else -%}
{%- for pp in site.data.project_periods -%}{%- if pp.module == i and cell_date >= pp.start and cell_date <= pp.end -%}{%- unless pj_a -%}{%- assign pj_a = cell_ts -%}{%- endunless -%}{%- assign pj_b = cell_ts -%}{%- endif -%}{%- endfor -%}
{%- endif -%}
{%- endunless -%}
{%- endfor -%}
{%- if pj_a -%}{%- capture note -%}{{ note }}<span>{{ pj_a | date: "%-m.%-d" }}{% if pj_a != pj_b %}–{{ pj_b | date: "%-m.%-d" }}{% endif %} 프로젝트 기간</span>{%- endcapture -%}{%- endif -%}
{%- if w -%}
<details class="fold"{% if has_latest %} open{% endif %}>
<summary class="fold__head"><span class="fold__name">{{ shown }}주차</span><span class="fold__meta">{{ mon_ts | date: "%-m.%-d" }} – {{ fri_ts | date: "%-m.%-d" }}</span><span class="fold__count">{{ w.items.size }}편</span></summary>
<div class="fold__body">
{%- for p in w.items -%}
<a class="row" href="{{ p.url | relative_url }}"><span class="row__date">{{ p.title | split: " · " | first | split: "] " | last }}</span><span class="row__main"><span class="row__title">{% if p.summary %}{{ p.summary }}{% else %}{{ p.excerpt | strip_html | strip_newlines | truncate: 64 }}{% endif %}</span></span><span class="row__aside">{% if p.url == latest_url %}<b>latest</b> {% endif %}{{ p.date | date: "%-m.%-d" }}</span></a>
{%- endfor -%}
{%- if note != "" -%}<p class="fold__note">{{ note }}</p>{%- endif -%}
</div>
</details>
{%- else -%}
<div class="fold fold--static"><div class="fold__head"><span class="fold__name">{{ shown }}주차</span><span class="fold__meta">{{ mon_ts | date: "%-m.%-d" }} – {{ fri_ts | date: "%-m.%-d" }}</span><span class="fold__count">프로젝트 기간</span></div></div>
{%- endif -%}
{%- endif -%}
{%- endfor -%}
</div>
{%- endif -%}
{%- comment -%} 원본 코드: _data/lecture_sources.yml 에서 이 모듈 것을 모아 행 목록으로. 버튼은 코드 팝업(code-popup.html, trigger=false 로 데이터만)을 연다 {%- endcomment -%}
{%- assign srcs = site.data.lecture_sources | default: empty_array | where: "module", i -%}
{%- if srcs.size > 0 -%}
<div class="src-links">
<details class="fold">
<summary class="fold__head"><span class="fold__name">원본 코드</span><span class="fold__meta">수업 폴더</span><span class="fold__count">{{ srcs.size }}개</span></summary>
<div class="fold__body">
<ul class="row-list">
{%- for s in srcs -%}
{%- assign s_prefix = "/assets/code/lecture/" | append: s.dir | append: "/" -%}
{%- assign s_files = site.static_files | where_exp: "f", "f.path contains s_prefix" -%}
{%- assign s_range = site.data.lecture_dates[s.dir] -%}
<li><button type="button" class="row code-popup-trigger" aria-haspopup="dialog" data-dir="lecture/{{ s.dir }}" title="{{ s.desc | escape }}"><span class="row__date">{{ s.dir }}</span><span class="row__main"><span class="row__title">{{ s.title }}</span></span><span class="row__aside">{% if s_range %}{{ s_range.start | date: "%-m.%-d" }}{% if s_range.end != s_range.start %} – {{ s_range.end | date: "%-m.%-d" }}{% endif %} · {% endif %}{{ s_files.size }}개 ▸</span></button></li>
{%- endfor -%}
</ul>
</div>
</details>
{%- for s in srcs -%}
{%- assign s_dir = "lecture/" | append: s.dir -%}
{%- include code-popup.html dir=s_dir trigger=false -%}
{%- endfor -%}
</div>
{%- endif -%}
</section>
{%- endfor -%}
</div>
</div>
