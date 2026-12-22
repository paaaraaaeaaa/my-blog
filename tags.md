---
title: "Tags"
layout: single
permalink: /tags/
classes: section-page
---

{%- comment -%}
  태그 모아보기. 첫 화면은 태그 지도(#all-tags), 태그를 고르면 그 태그의 글만 보여준다(footer/custom.html 의 [data-tag-view]).
  JS가 꺼져 있으면 모든 태그의 글이 그대로 펼쳐진다. 모든 태그 화면은 _data/tag_map.yml 의 대분류 → 소분류로 가지를 뻗은 지도다.
  글 머리·홈의 태그 칩이 /tags/#태그 로 연결된다. 앵커는 `slugify`(두 곳이 같아야 함).
  스타일: site.css 11장 .browse--single, "20." .tag-map .gloss-find
{%- endcomment -%}

{%- comment -%} 표기만 다른 태그(TypeScript · typescript)는 slug가 같으므로 하나로 합친다. tag_rank 한 칸 = 편수+1000|이름|slug|합친 이름들(~) {%- endcomment -%}
{%- assign pairs = "" | split: "," -%}
{%- for t in site.tags -%}
{%- capture entry -%}{{ t[0] | slugify }}|{{ t[0] }}{%- endcapture -%}
{%- assign pairs = pairs | push: entry -%}
{%- endfor -%}
{%- assign pairs = pairs | sort -%}
{%- assign none = "" | split: "," -%}
{%- assign tag_rank = none -%}
{%- assign names = "" -%}
{%- assign merged = none -%}
{%- for p in pairs -%}
{%- assign parts = p | split: "|" -%}
{%- assign next_slug = pairs[forloop.index] | split: "|" | first -%}
{%- assign names = names | append: "~" | append: parts[1] -%}
{%- assign name = parts[1] -%}{%- assign same = site.tags[name] -%}{%- assign merged = merged | concat: same -%}
{%- if next_slug != parts[0] -%}
{%- capture entry -%}{{ merged.size | plus: 1000 }}|{{ parts[1] }}|{{ parts[0] }}|{{ names }}{%- endcapture -%}
{%- assign tag_rank = tag_rank | push: entry -%}
{%- assign names = "" -%}{%- assign merged = none -%}
{%- endif -%}
{%- endfor -%}
{%- assign tag_rank = tag_rank | sort | reverse -%}

<header class="page-intro is-signal">
<p class="term__cmd">grep -h tags _posts/**/*.md | sort | uniq -c</p>
<h1 class="page-intro__title">태그로 모아보기</h1>
<p class="page-intro__desc">태그를 누르면 그 태그가 붙은 글만 보여요.</p>
<p class="page-intro__stats"><span>태그 <b>{{ tag_rank.size }}</b>개</span><span>글 <b>{{ site.posts.size }}</b>편</span></p>
</header>

<div class="browse browse--single is-signal">
<div class="browse__main" data-tag-view>
<section class="module-panel" id="all-tags">
<h2 class="browse__title">모든 태그</h2>
<p class="browse__facts" data-tag-hint>비슷한 태그끼리 가지로 묶었어요.</p>
<label class="gloss-find" for="tag-find-input">
<span class="gloss-find__prompt" aria-hidden="true">$ grep -i</span>
<input id="tag-find-input" class="gloss-find__input" type="search" placeholder="태그 찾기" aria-label="태그 찾기" autocomplete="off" data-tag-find>
</label>
<p class="jump-status" aria-live="polite" data-tag-status></p>
<div class="tag-map" data-tag-map>
{%- assign mapped = "|" -%}
{%- for topic in site.data.tag_map -%}
{%- assign topic_n = 0 -%}
{%- capture branches -%}
{%- for branch in topic.branches -%}
{%- assign want = "|" -%}
{%- for w in branch.tags -%}{%- assign ws = w | slugify -%}{%- assign want = want | append: ws | append: "|" -%}{%- endfor -%}
{%- assign mapped = mapped | append: want -%}
{%- include tag-map-tags.html name=branch.name want=want -%}
{%- assign topic_n = topic_n | plus: k -%}
{%- endfor -%}
{%- endcapture -%}
<section class="tag-map__topic">
<div class="tag-map__head"><h3 class="tag-map__name">{{ topic.name }}</h3><span class="tag-map__total">{{ topic_n }}개</span></div>
<ul class="tag-map__branches">{{ branches }}</ul>
</section>
{%- endfor -%}
{%- assign rest = "|" -%}
{%- for e in tag_rank -%}{%- assign parts = e | split: "|" -%}{%- assign key = parts[2] | prepend: "|" | append: "|" -%}{%- unless mapped contains key -%}{%- assign rest = rest | append: parts[2] | append: "|" -%}{%- endunless -%}{%- endfor -%}
{%- if rest != "|" -%}
<section class="tag-map__topic">
<div class="tag-map__head"><h3 class="tag-map__name">아직 분류 전</h3></div>
<ul class="tag-map__branches">{%- include tag-map-tags.html name="새 태그" want=rest -%}</ul>
</section>
{%- endif -%}
</div>
</section>
{%- for e in tag_rank -%}
{%- assign parts = e | split: "|" -%}
{%- assign tag_name = parts[1] -%}
{%- assign tag_posts = none -%}
{%- assign tag_names = parts[3] | split: "~" -%}
{%- for n in tag_names offset: 1 -%}{%- assign same = site.tags[n] -%}{%- assign tag_posts = tag_posts | concat: same -%}{%- endfor -%}
{%- assign tag_posts = tag_posts | sort: "date" | reverse -%}
<section class="module-panel" id="{{ parts[2] }}" hidden>
<p class="tag-back"><a href="#all-tags"><span aria-hidden="true">←</span> 모든 태그</a></p>
<h2 class="browse__title">#{{ tag_name }}</h2>
<p class="browse__facts"><span>{{ tag_posts.size }}편</span></p>
<ul class="row-list">
{%- for post in tag_posts -%}
{%- assign cat = post.categories | first -%}
<li><a class="row is-{{ cat | downcase }}" href="{{ post.url | relative_url }}"><span class="row__date">{{ post.date | date: "%Y.%m.%d" }}</span><span class="row__main"><span class="row__title">{{ post.title }}</span>{% if post.summary %}<span class="row__sub">{{ post.summary }}</span>{% endif %}</span><span class="row__aside"><span class="cat-label">{{ cat | default: "글" }}</span></span></a></li>
{%- endfor -%}
</ul>
</section>
{%- endfor -%}
</div>
</div>
