---
title: "Tags"
layout: single
permalink: /tags/
classes: section-page
---

{%- comment -%}
  태그 모아보기. 왼쪽은 많이 쓴 태그 12개 + "모든 태그", 오른쪽은 고른 하나만 보여준다(footer/custom.html 의 [data-tag-view]).
  JS가 꺼져 있으면 모든 태그의 글이 그대로 펼쳐진다. 모든 태그 화면은 2편 이상 쓴 태그가 위에, 1편짜리는 접어 둔다.
  글 머리·홈의 태그 칩이 /tags/#태그 로 연결된다. 앵커는 `slugify`(두 곳이 같아야 함).
  스타일: site.css 11장 .browse .fold, "20." .tag-cloud
{%- endcomment -%}

{%- assign tag_rank = "" | split: "," -%}
{%- for t in site.tags -%}
{%- capture entry -%}{{ t[1].size | plus: 1000 }}|{{ t[0] }}{%- endcapture -%}
{%- assign tag_rank = tag_rank | push: entry -%}
{%- endfor -%}
{%- assign tag_rank = tag_rank | sort | reverse -%}

<header class="page-intro is-signal">
<p class="term__cmd">grep -h tags _posts/**/*.md | sort | uniq -c</p>
<h1 class="page-intro__title">태그로 모아보기</h1>
<p class="page-intro__desc">태그를 누르면 그 태그가 붙은 글만 보여요.</p>
<p class="page-intro__stats"><span>태그 <b>{{ tag_rank.size }}</b>개</span><span>글 <b>{{ site.posts.size }}</b>편</span></p>
</header>

<div class="browse is-signal">
<nav class="browse__nav browse__nav--tight" aria-label="많이 쓴 태그">
{%- for e in tag_rank limit: 12 -%}{%- assign parts = e | split: "|" -%}
<a class="split__item" href="#{{ parts[1] | slugify }}"><span class="folder__name">#{{ parts[1] }}</span><span class="folder__count">{{ parts[0] | minus: 1000 }}편</span></a>
{%- endfor -%}
<a class="split__item" href="#all-tags"><span class="folder__name">모든 태그</span><span class="folder__count">{{ tag_rank.size }}개</span></a>
</nav>
<div class="browse__main" data-tag-view>
{%- for e in tag_rank -%}
{%- assign tag_name = e | split: "|" | last -%}
{%- assign tag_posts = site.tags[tag_name] | sort: "date" | reverse -%}
<section class="module-panel" id="{{ tag_name | slugify }}"{% unless forloop.first %} hidden{% endunless %}>
<h2 class="browse__title">#{{ tag_name }}</h2>
<p class="browse__facts"><span>{{ tag_posts.size }}편</span>{% if forloop.index > 12 %}<a href="#all-tags">모든 태그</a>{% endif %}</p>
<ul class="row-list">
{%- for post in tag_posts -%}
{%- assign cat = post.categories | first -%}
<li><a class="row is-{{ cat | downcase }}" href="{{ post.url | relative_url }}"><span class="row__date">{{ post.date | date: "%Y.%m.%d" }}</span><span class="row__main"><span class="row__title">{{ post.title }}</span>{% if post.summary %}<span class="row__sub">{{ post.summary }}</span>{% endif %}</span><span class="row__aside"><span class="cat-label">{{ cat | default: "글" }}</span></span></a></li>
{%- endfor -%}
</ul>
</section>
{%- endfor -%}
{%- assign single_n = 0 -%}
<section class="module-panel" id="all-tags" hidden>
<h2 class="browse__title">모든 태그</h2>
<p class="browse__facts"><span>많이 쓴 순</span></p>
<div class="tag-cloud">
{%- for e in tag_rank -%}{%- assign parts = e | split: "|" -%}{%- assign n = parts[0] | minus: 1000 -%}
{%- if n >= 2 -%}<a href="#{{ parts[1] | slugify }}">#{{ parts[1] }}<span class="tag-cloud__n">{{ n }}</span></a>{%- else -%}{%- assign single_n = single_n | plus: 1 -%}{%- endif -%}
{%- endfor -%}
</div>
{%- if single_n > 0 -%}
<div class="folds">
<details class="fold">
<summary class="fold__head"><span class="fold__name">1편짜리 태그</span><span class="fold__count">{{ single_n }}개</span></summary>
<div class="fold__body"><div class="tag-cloud">
{%- for e in tag_rank -%}{%- assign parts = e | split: "|" -%}{%- assign n = parts[0] | minus: 1000 -%}
{%- if n < 2 -%}<a href="#{{ parts[1] | slugify }}">#{{ parts[1] }}</a>{%- endif -%}
{%- endfor -%}
</div></div>
</details>
</div>
{%- endif -%}
</section>
</div>
</div>
