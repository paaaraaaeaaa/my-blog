---
title: "Glossary"
layout: single
permalink: /glossary/
classes: section-page
---

{%- comment -%}
  개념 용어집. 글에서 개념 카드로 쓴 항목("- **용어**" 바로 아래 "  - 설명" 줄)을 빌드할 때 자동으로 모은다.
  따로 적을 것이 없다: 학습노트에 개념 카드를 쓰면 이 페이지에 저절로 올라온다.
  왼쪽에서 모듈을 고르면 오른쪽에 그 모듈의 글이 날짜순으로 접혀 있고, 펼치면 용어가 나온다. 스타일: site.css 11장 .browse .fold
{%- endcomment -%}

{%- assign orders = "1,2,3,4,5,0" | split: "," -%}
{%- assign src_posts = site.posts | sort: "date" -%}
{%- assign counts = "" | split: "," -%}
{%- assign total = 0 -%}
{%- assign shown_m = "1" -%}
{%- capture panels -%}
{%- for mkey in orders -%}
{%- assign m = mkey | plus: 0 -%}
{%- assign m_n = 0 -%}
{%- capture folds -%}
{%- for post in src_posts -%}
{%- assign pm = post.module | default: 0 -%}
{%- if pm == m -%}
{%- comment -%} site.posts 의 content 는 이미 HTML 로 변환된 상태다. 개념 카드 = <li><strong>용어</strong> 바로 뒤에 <ul> {%- endcomment -%}
{%- assign chunks = post.content | split: "<li><strong>" -%}
{%- assign p_n = 0 -%}{%- assign p_names = "" -%}
{%- capture rows -%}
{%- for chunk in chunks offset: 1 -%}
{%- assign halves = chunk | split: "</strong>" -%}
{%- assign rest = halves[1] | strip -%}
{%- assign rest_head = rest | slice: 0, 4 -%}
{%- if rest_head == "<ul>" -%}
{%- assign term = halves[0] | strip_html | strip -%}
{%- if term != "" -%}
{%- assign first_li = rest | split: "<li>" | slice: 1, 1 | first | split: "</li>" | first -%}
{%- assign p_n = p_n | plus: 1 -%}{%- assign short = term | split: " (" | first -%}{%- if p_n > 1 -%}{%- assign p_names = p_names | append: " · " -%}{%- endif -%}{%- assign p_names = p_names | append: short -%}
<li data-gloss-item><a class="row" href="{{ post.url | relative_url }}"><span class="row__main"><span class="row__title">{{ term }}</span><span class="row__sub">{{ first_li | strip_html | strip_newlines | strip | truncate: 120 }}</span></span></a></li>
{%- endif -%}
{%- endif -%}
{%- endfor -%}
{%- endcapture -%}
{%- if p_n > 0 -%}
{%- assign m_n = m_n | plus: p_n -%}
<details class="fold" data-gloss-group><summary class="fold__head"><span class="fold__name">{{ post.title | strip_html | split: "] " | last }}</span><span class="fold__meta">{{ p_names }}</span><span class="fold__count">{{ p_n }}개</span></summary><div class="fold__body"><ul class="row-list">{{ rows }}</ul></div></details>
{%- endif -%}
{%- endif -%}
{%- endfor -%}
{%- endcapture -%}
{%- assign counts = counts | push: m_n -%}
{%- assign total = total | plus: m_n -%}
{%- if m_n > 0 -%}
{%- if m > 0 -%}{%- assign shown_m = mkey -%}{%- endif -%}
<section class="module-panel" id="panel-m{{ m }}" data-panel="m{{ m }}" role="tabpanel" tabindex="0" aria-labelledby="tab-m{{ m }}" hidden>
<h2 class="browse__title">{% if m > 0 %}{{ site.data.modules[mkey] | default: "모듈" }}{% else %}모듈 없음{% endif %}</h2>
<div class="folds folds--terms">{{ folds }}</div>
</section>
{%- endif -%}
{%- endfor -%}
{%- endcapture -%}

<header class="page-intro is-signal">
<p class="term__cmd">cd ~/glossary</p>
<h1 class="page-intro__title">개념 용어집</h1>
<p class="page-intro__desc">학습노트에서 정리한 용어입니다. 누르면 설명한 글로 이동합니다.</p>
<p class="page-intro__stats"><span>용어 <b>{{ total }}</b>개</span></p>
</header>

{%- if total > 0 -%}
<div class="browse is-signal" data-browse>
<div class="browse__nav" role="tablist" aria-label="모듈 선택" aria-orientation="vertical">
{%- for mkey in orders -%}
{%- assign m_n = counts[forloop.index0] -%}
{%- if m_n > 0 -%}
<button type="button" class="split__item{% if mkey == shown_m %} is-on{% endif %}" id="tab-m{{ mkey }}" data-tab="m{{ mkey }}" role="tab" aria-selected="{% if mkey == shown_m %}true{% else %}false{% endif %}" aria-controls="panel-m{{ mkey }}"><span class="split__idx">{% if mkey == "0" %}--{% else %}M{{ mkey }}{% endif %}</span><span class="folder__name">{% if mkey == "0" %}모듈 없음{% else %}{{ site.data.modules[mkey] | default: "모듈" }}{% endif %}</span><span class="folder__count">{{ m_n }}개</span></button>
{%- endif -%}
{%- endfor -%}
</div>
<div class="browse__main">
<label class="gloss-find" for="gloss-find-input">
<span class="gloss-find__prompt" aria-hidden="true">$ grep -i</span>
<input id="gloss-find-input" class="gloss-find__input" type="search" placeholder="모든 모듈에서 용어 찾기" aria-label="모든 모듈에서 용어 찾기" autocomplete="off" data-gloss-find>
</label>
<p class="jump-status" aria-live="polite" data-gloss-status></p>
{%- capture shown_at -%}aria-labelledby="tab-m{{ shown_m }}"{%- endcapture -%}
{%- capture shown_hidden -%}{{ shown_at }} hidden{%- endcapture -%}
{{ panels | replace: shown_hidden, shown_at }}
</div>
</div>
{%- else -%}
<p class="empty-note">아직 정리된 용어가 없습니다.</p>
{%- endif -%}
