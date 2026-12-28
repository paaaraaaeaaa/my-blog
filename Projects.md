---
title: "Projects"
layout: single
permalink: /projects/
classes: section-page
---

{%- comment -%}
  Projects = 모듈마다 하나씩 나오는 결과물(총 5개) + 결과물별 연동기 시리즈.
  - 결과물 글: categories [Projects], type 없음, module: N
    project_name, tagline, role, period, team, stack, thumb (선택) live_url, repo_url, tags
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

{%- comment -%} 결과물을 최신순으로 한 번에 보여준다: 화면 사진 | 이름 · 한 줄 소개 · 역할 · 기간 · 기술. 연동기는 그 아래 목록으로 편다.
  글 앞머리: tagline(없으면 excerpt) role period team stack(없으면 tags) thumb(화면 사진, 장식이라 대체 글 없음) {%- endcomment -%}
<div class="works is-projects">
{%- assign works = main_posts | sort: "module" | reverse -%}
{%- for project in works -%}
{%- assign chapters = series_posts | where: "module", project.module | sort: "level_order" -%}
{%- assign stack = project.stack | default: project.tags -%}
<article class="work{% unless project.thumb %} work--text{% endunless %}" id="m{{ project.module }}">
{% if project.thumb %}<a class="work__shot" href="{{ project.url | relative_url }}" tabindex="-1" aria-hidden="true"><img src="{{ project.thumb | relative_url }}" alt="" width="1600" height="1000" loading="lazy"></a>{% endif %}
<div class="work__body">
<h2 class="browse__title"><a href="{{ project.url | relative_url }}">{{ project.project_name | default: project.title }}</a></h2>
<p class="work__tagline">{{ project.tagline | default: project.excerpt | strip_html | strip_newlines | truncate: 90 }}</p>
<dl class="work__facts">
{% if project.role %}<div><dt>역할</dt><dd>{{ project.role }}{% if project.team %} ({{ project.team }}인 팀){% endif %}</dd></div>{% endif %}
<div><dt>기간</dt><dd>{% if project.period %}{{ project.period }}{% else %}{{ project.date | date: "%Y.%m.%d" }}{% endif %} · M{{ project.module }}</dd></div>
<div><dt>기술</dt><dd>{{ stack | join: ", " }}</dd></div>
</dl>
<div class="work__links">
<a class="btn-line" href="{{ project.url | relative_url }}"><span class="visually-hidden">{{ project.project_name }} </span>회고 읽기</a>
{% if project.live_url %}<a class="btn-line" href="{{ project.live_url }}" target="_blank" rel="noopener"><span class="visually-hidden">{{ project.project_name }} </span>라이브 사이트 <span class="arr" aria-hidden="true">↗</span></a>{% endif %}
{% if project.repo_url %}<a class="btn-line" href="{{ project.repo_url }}" target="_blank" rel="noopener"><span class="visually-hidden">{{ project.project_name }} </span>GitHub <span class="arr" aria-hidden="true">↗</span></a>{% endif %}
</div>
</div>
{%- if chapters.size > 0 -%}
<section class="sheet work__series">
<div class="sheet__head"><h3 class="sheet__name">연동기</h3><p class="sheet__meta">만들며 막혔던 문제 {{ chapters.size }}편</p></div>
<div class="sheet__body">
<ul class="row-list">
{%- for post in chapters -%}
<li><a class="row" href="{{ post.url | relative_url }}"><span class="row__date">{{ post.date | date: "%m.%d" }}</span><span class="row__main"><span class="row__title">{{ post.title }}</span></span></a></li>
{%- endfor -%}
</ul>
</div>
</section>
{%- endif -%}
</article>
{%- endfor -%}
</div>

{%- capture rest -%}
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign done = main_posts | where: "module", i -%}
{%- if done.size == 0 -%}
<li class="roadmap__stop is-{% if i > current %}upcoming{% else %}current{% endif %}"><a class="roadmap__main" href="{{ '/cloud/' | relative_url }}#m{{ i }}"><span class="roadmap__st">{% if i > current %}[todo]{% else %}[running]{% endif %}</span><span class="roadmap__name">M{{ i }} {{ site.data.modules[key] | default: "미정" }}</span><span class="roadmap__meta">{% if i > current %}시작 전{% else %}모듈이 끝나면 공개{% endif %}</span></a></li>
{%- endif -%}
{%- endfor -%}
{%- endcapture -%}
{%- if rest != "" -%}
<div class="section-head"><h2>다음 결과물</h2></div>
<ol class="roadmap">{{ rest }}</ol>
{%- endif -%}
