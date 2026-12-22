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

{%- comment -%} 결과물이 있는 모듈은 두 칸(왼쪽 결과물 | 오른쪽 연동기), 진행 중·시작 전 모듈은 맨 아래 홈 로드맵과 같은 행(.roadmap)으로 모은다 {%- endcomment -%}
{%- capture rest -%}
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign project = main_posts | where_exp: "p", "p.module == i" | first -%}
{%- unless project -%}
<li class="roadmap__stop is-{% if i < current %}done{% elsif i == current %}current{% else %}upcoming{% endif %}"><a class="roadmap__main" href="{{ '/cloud/' | relative_url }}#m{{ i }}"><span class="roadmap__st">{% if i < current %}[done]{% elsif i == current %}[running]{% else %}[todo]{% endif %}</span><span class="roadmap__name">M{{ i }} {{ site.data.modules[key] | default: "미정" }}</span><span class="roadmap__meta">{% if i < current %}회고 준비 중{% elsif i == current %}모듈이 끝나면 공개{% else %}시작 전{% endif %}</span></a></li>
{%- endunless -%}
{%- endfor -%}
{%- endcapture -%}
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign project = main_posts | where_exp: "p", "p.module == i" | first -%}
{%- assign mod_series = series_posts | where_exp: "p", "p.module == i" -%}
{%- if project -%}
<div class="section-head"><h2>M{{ i }} {{ site.data.modules[key] | default: "미정" }}</h2><span class="section-head__aside">[done] {{ project.date | date: "%Y.%m.%d" }}</span></div>
<article class="proj-card{% if mod_series.size > 0 %} proj-card--split{% endif %}">
<div class="proj-card__main">
{% if project.project_name %}<span class="proj-card__name">{{ project.project_name }}</span>
{% endif %}<a class="proj-card__title" href="{{ project.url | relative_url }}">{{ project.title }}</a>
{% if project.excerpt %}<p class="proj-card__excerpt">{{ project.excerpt | strip_html | strip_newlines | truncate: 160 }}</p>{% endif %}
{% if project.tags.size > 0 %}<div class="proj-card__tags">{% for tag in project.tags limit: 4 %}<span>#{{ tag }}</span>{% endfor %}</div>{% endif %}
<div class="proj-card__links">
<a class="btn-line" href="{{ project.url | relative_url }}">회고 읽기</a>
{% if project.live_url %}<a class="btn-solid" href="{{ project.live_url }}" target="_blank" rel="noopener">라이브 사이트</a>{% endif %}
{% if project.repo_url %}<a class="{% if project.live_url %}btn-line{% else %}btn-solid{% endif %}" href="{{ project.repo_url }}" target="_blank" rel="noopener">GitHub</a>{% endif %}
</div>
</div>
{%- if mod_series.size > 0 -%}
<aside class="proj-card__side" aria-label="연동기">
{%- assign series_groups = mod_series | group_by: "topic" -%}
{%- for g in series_groups -%}
{%- assign chapters = g.items | sort: "level_order" -%}
<div class="proj-series">
<div class="proj-series__head"><span class="proj-series__title">{{ g.name }}</span><span class="proj-series__count">{{ chapters.size }}편</span></div>
<ol class="chapter-list">
{%- for post in chapters -%}
<li><a class="chapter" href="{{ post.url | relative_url }}">
<span class="chapter__num">{{ forloop.index | prepend: "0" | slice: -2, 2 }}</span>
<span class="chapter__body">
<span class="chapter__top">{% if post.tags.size > 0 %}<span class="chapter__tag">{{ post.tags | first }}</span>{% endif %}<span class="chapter__date">{{ post.date | date: "%-m.%-d" }}</span></span>
<span class="chapter__title">{{ post.title }}</span>
</span>
</a></li>
{%- endfor -%}
</ol>
</div>
{%- endfor -%}
</aside>
{%- endif -%}
</article>
{%- endif -%}
{%- endfor -%}

{%- if rest != "" -%}
<div class="section-head"><h2>다음 모듈</h2><span class="section-head__aside">결과물 {{ main_posts.size }} / 5</span></div>
<ol class="roadmap" aria-label="아직 결과물이 없는 모듈">{{ rest }}</ol>
{%- endif -%}
