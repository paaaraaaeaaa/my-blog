---
title: "Projects"
layout: single
permalink: /projects/
classes: section-page
---

{%- comment -%}
  Projects = 모듈마다 하나씩 나오는 결과물(총 5개) + 결과물별 연동기 시리즈.
  - 결과물 글: categories [Projects], type 없음, module: N
    (선택) project_name, banner_emoji, live_url, repo_url, tags
    (live_url이 없으면 repo_url의 GitHub 버튼이 강조 버튼이 된다)
  - 연동기 글: categories [Projects], type: practice, module: N, topic, level_order
  스타일: assets/css/site.css "13. Projects"
{%- endcomment -%}

{%- assign empty_array = "" | split: "," -%}
{%- assign cat_posts = site.categories.Projects | default: empty_array -%}
{%- assign main_posts = cat_posts | where_exp: "p", "p.type == nil" -%}
{%- assign series_posts = cat_posts | where_exp: "p", "p.type == 'practice'" -%}
{%- assign daily_posts = site.categories.Cloud | default: empty_array | where_exp: "p", "p.type != 'practice'" | where_exp: "p", "p.module" -%}
{%- assign current = 1 -%}
{%- for p in daily_posts -%}{%- if p.module > current -%}{%- assign current = p.module -%}{%- endif -%}{%- endfor -%}

<header class="page-intro page-intro--art is-projects">
<div class="page-intro__text">
<p class="term__cmd">cd ~/projects</p>
<h1 class="page-intro__title">모듈마다 하나씩, 다섯 개의 결과물</h1>
<p class="page-intro__desc">모듈이 끝날 때마다 나온 팀 프로젝트와 회고입니다.</p>
<p class="page-intro__stats"><span>결과물 <b>{{ main_posts.size }}</b> / 5</span><span>연동기 <b>{{ series_posts.size }}</b>편</span></p>
</div>
{% include folder-art.html key="projects" %}
</header>

{%- comment -%} 왼쪽에서 모듈을 고르면 오른쪽에 그 결과물 하나만 보인다. 처음에는 가장 최근 결과물 {%- endcomment -%}
{%- assign shown_m = main_posts | map: "module" | sort | last | default: 1 -%}
<div class="browse is-projects" data-browse>
<div class="browse__nav" role="tablist" aria-label="모듈 선택" aria-orientation="vertical">
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign project = main_posts | where_exp: "p", "p.module == i" | first -%}
<button type="button" class="split__item{% if i == shown_m %} is-on{% endif %}" id="tab-m{{ i }}" data-tab="m{{ i }}" role="tab" aria-selected="{% if i == shown_m %}true{% else %}false{% endif %}" aria-controls="panel-m{{ i }}"><span class="split__idx">M{{ i }}</span><span class="folder__name">{% if project.project_name %}{{ project.project_name }}{% else %}{{ site.data.modules[key] | default: "미정" }}{% endif %}</span><span class="folder__count">{% if project %}[done] {{ project.date | date: "%Y.%m" }}{% elsif i == current %}[running]{% else %}[todo]{% endif %}</span></button>
{%- endfor -%}
</div>
<div class="browse__main">
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign project = main_posts | where_exp: "p", "p.module == i" | first -%}
{%- assign mod_series = series_posts | where_exp: "p", "p.module == i" -%}
<section class="module-panel" id="panel-m{{ i }}" data-panel="m{{ i }}" role="tabpanel" tabindex="0" aria-labelledby="tab-m{{ i }}"{% if i != shown_m %} hidden{% endif %}>
{%- if project -%}
<p class="browse__facts"><span>{{ site.data.modules[key] }}</span><span>{{ project.date | date: "%Y.%m.%d" }}</span></p>
<h2 class="browse__title"><a href="{{ project.url | relative_url }}">{{ project.title }}</a></h2>
{% if project.excerpt %}<p class="proj__excerpt">{{ project.excerpt | strip_html | strip_newlines | truncate: 160 }}</p>{% endif %}
{% if project.tags.size > 0 %}<p class="browse__facts">{% for tag in project.tags limit: 4 %}<span>#{{ tag }}</span>{% endfor %}</p>{% endif %}
<div class="proj__links">
<a class="btn-line" href="{{ project.url | relative_url }}">회고 읽기</a>
{% if project.live_url %}<a class="btn-solid" href="{{ project.live_url }}" target="_blank" rel="noopener">라이브 사이트</a>{% endif %}
{% if project.repo_url %}<a class="{% if project.live_url %}btn-line{% else %}btn-solid{% endif %}" href="{{ project.repo_url }}" target="_blank" rel="noopener">GitHub</a>{% endif %}
</div>
{%- assign series_groups = mod_series | group_by: "topic" -%}
{%- for g in series_groups -%}
{%- assign chapters = g.items | sort: "level_order" -%}
<div class="section-head"><h3>{{ g.name }}</h3><span class="section-head__aside">{{ chapters.size }}편</span></div>
<ol class="row-list">
{%- for post in chapters -%}
<li><a class="row" href="{{ post.url | relative_url }}"><span class="row__date">{{ forloop.index | prepend: "0" | slice: -2, 2 }}</span><span class="row__main"><span class="row__title">{{ post.title }}</span></span><span class="row__aside">{{ post.tags | first }}</span></a></li>
{%- endfor -%}
</ol>
{%- endfor -%}
{%- else -%}
<h2 class="browse__title">{{ site.data.modules[key] | default: "미정" }}</h2>
<p class="browse__facts"><span>{% if i > current %}아직 시작 전입니다.{% else %}모듈이 끝나면 결과물을 공개합니다.{% endif %}</span>{% if i <= current %}<a class="is-cloud" href="{{ '/cloud/' | relative_url }}#m{{ i }}">학습노트 <span class="arr" aria-hidden="true">↗</span></a>{% endif %}</p>
{%- endif -%}
</section>
{%- endfor -%}
</div>
</div>
