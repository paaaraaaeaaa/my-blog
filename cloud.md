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
  스타일: assets/css/site.css "11. Cloud"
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

<div class="stages is-cloud" role="tablist" aria-label="모듈 선택">
{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign mod_posts = daily_posts | where_exp: "p", "p.module == i" -%}
{%- if i < current -%}{%- assign st = "done" -%}{%- assign st_label = "done" -%}
{%- elsif i == current -%}{%- assign st = "current" -%}{%- assign st_label = "running" -%}
{%- else -%}{%- assign st = "upcoming" -%}{%- assign st_label = "todo" -%}{%- endif -%}
{%- comment -%} 진행 중 모듈의 막대는 일정(_data/module_schedule.yml)만큼 채운다. 일정이 없으면 가득 {%- endcomment -%}
{%- assign fill = 100 -%}
{%- assign sc = site.data.module_schedule[key] -%}
{%- if st == "current" and sc.start and sc.end -%}
{%- assign sc_a = sc.start | date: "%s" | plus: 0 -%}{%- assign sc_b = sc.end | date: "%s" | plus: 86400 -%}{%- assign sc_len = sc_b | minus: sc_a -%}
{%- assign fill = site.time | date: "%s" | minus: sc_a | times: 100 | divided_by: sc_len | at_least: 0 | at_most: 100 -%}
{%- endif -%}
<button type="button" class="stage is-{{ st }}{% if i == current %} is-active{% endif %}" data-tab="m{{ i }}" role="tab" aria-selected="{% if i == current %}true{% else %}false{% endif %}" aria-controls="panel-m{{ i }}">
<span class="stage__seg" aria-hidden="true">{% unless st == "upcoming" %}<span class="track__fill" style="width: {{ fill }}%;"></span>{% endunless %}</span>
<span class="stage__status">{{ st_label }}</span>
<span class="stage__name">M{{ i }} {{ site.data.modules[key] | default: "미정" }}</span>
<span class="stage__meta">{{ mod_posts.size }}편</span>
</button>
{%- endfor -%}
</div>

{%- for i in (1..5) -%}
{%- assign key = i | append: "" -%}
{%- assign mod_posts = daily_posts | where_exp: "p", "p.module == i" | sort: "date" -%}
{%- assign mod_practice = practice_posts | where_exp: "p", "p.module == i" -%}
{%- assign mod_project = proj_main | where_exp: "p", "p.module == i" | first -%}
<section class="tab-panel module-panel" id="panel-m{{ i }}" data-panel="m{{ i }}" role="tabpanel"{% if i != current %} hidden{% endif %}>
<div class="module-panel__head">
<div class="module-panel__titles">
<h2 class="module-panel__title">M{{ i }} {{ site.data.modules[key] | default: "미정" }}</h2>
</div>
{%- if mod_posts.size > 0 -%}
<div class="module-stats">
<div class="stat">
<span class="stat__label">기간</span>
<span class="stat__value">{{ mod_posts.first.date | date: "%-m.%-d" }} – {{ mod_posts.last.date | date: "%-m.%-d" }}</span>
</div>
<div class="stat">
<span class="stat__label">학습노트</span>
<span class="stat__value">{{ mod_posts.size }}<small>편</small></span>
</div>
{%- if mod_practice.size > 0 -%}
<a class="stat stat--link is-database" href="{{ '/database/' | relative_url }}#problems-m{{ i }}">
<span class="stat__body"><span class="stat__label">문제풀이</span><span class="stat__value">{{ mod_practice.size }}<small>편</small></span></span>
<span class="stat__cta">cd ../database <span class="arr" aria-hidden="true">→</span></span>
</a>
{%- else -%}
<div class="stat stat--muted"><span class="stat__label">문제풀이</span><span class="stat__value">아직 없음</span></div>
{%- endif -%}
{%- if mod_project -%}
<a class="stat stat--link is-projects" href="{{ mod_project.url | relative_url }}">
<span class="stat__body"><span class="stat__label">결과물</span><span class="stat__value">{{ mod_project.project_name | default: mod_project.title | truncate: 16 }}</span></span>
<span class="stat__cta">cat retro.md <span class="arr" aria-hidden="true">→</span></span>
</a>
{%- else -%}
<div class="stat stat--muted"><span class="stat__label">결과물</span><span class="stat__value">모듈이 끝나면 공개</span></div>
{%- endif -%}
</div>
{%- endif -%}
</div>

{%- if mod_posts.size == 0 -%}
<p class="empty-note">모듈 {{ i }}은 아직 시작 전입니다. 첫 학습노트를 쓰면 이곳에 주 단위 달력이 생깁니다.</p>
{%- else -%}
{%- assign weeks = mod_posts | group_by_exp: "p", "p.date | date: '%G-%V'" -%}
{%- assign latest_url = mod_posts.last.url -%}
<div class="section-head"><h2>학습 달력</h2><span class="section-head__aside">{{ weeks.size }}주 · {{ mod_posts.size }}편</span></div>
<div class="week-grid" role="list">
<div class="week-grid__head" aria-hidden="true"><span></span><span>월</span><span>화</span><span>수</span><span>목</span><span>금</span></div>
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
<div class="week" role="listitem">
<div class="week__label"><span class="week__n">{{ shown }}주차</span><span class="week__range">{{ mon_ts | date: "%-m.%-d" }}–{{ fri_ts | date: "%-m.%-d" }}</span></div>
{%- for d in (1..5) -%}
{%- assign cell_off = d | minus: 1 | times: 86400 -%}
{%- assign cell_ts = mon_ts | plus: cell_off -%}
{%- assign cell_date = cell_ts | date: "%Y-%m-%d" -%}
{%- assign hit = nil -%}
{%- for p in w.items -%}{%- assign pu = p.date | date: "%u" | plus: 0 -%}{%- if pu == d -%}{%- assign hit = p -%}{%- endif -%}{%- endfor -%}
{%- if hit -%}
<a class="day{% if hit.url == latest_url %} is-latest{% endif %}" href="{{ hit.url | relative_url }}" title="{{ hit.excerpt | strip_html | strip_newlines | escape }}">
<span class="day__top"><span class="day__n">{{ hit.title }}</span><span class="day__date">{{ hit.date | date: "%-m.%-d" }}</span></span>
{%- if hit.summary -%}<span class="day__summary">{{ hit.summary }}</span>{%- else -%}<span class="day__text">{{ hit.excerpt | strip_html | strip_newlines | truncate: 64 }}</span>{%- endif -%}
</a>
{%- elsif site.data.holidays contains cell_date -%}
<span class="day day--off"><span class="day__date">{{ cell_ts | date: "%-m.%-d" }}</span><span class="day__note">휴일</span></span>
{%- else -%}
{%- assign proj_hit = nil -%}
{%- for pp in site.data.project_periods -%}{%- if pp.module == i and cell_date >= pp.start and cell_date <= pp.end -%}{%- assign proj_hit = pp -%}{%- endif -%}{%- endfor -%}
{%- if proj_hit -%}
<span class="day day--project" title="{{ proj_hit.label | escape }}"><span class="day__date">{{ cell_ts | date: "%-m.%-d" }}</span><span class="day__note">프로젝트 기간</span></span>
{%- else -%}
<span class="day day--empty" aria-hidden="true"><span class="day__date">{{ cell_ts | date: "%-m.%-d" }}</span></span>
{%- endif -%}
{%- endif -%}
{%- endfor -%}
</div>
{%- endif -%}
{%- endfor -%}
</div>
{%- endif -%}
{%- comment -%} 원본 코드: _data/lecture_sources.yml 에서 이 모듈 것을 모아 행 목록으로. 버튼은 코드 팝업(code-popup.html, trigger=false 로 데이터만)을 연다 {%- endcomment -%}
{%- assign srcs = site.data.lecture_sources | default: empty_array | where: "module", i -%}
{%- if srcs.size > 0 -%}
<div class="src-links">
<div class="section-head"><h2>원본 코드</h2><span class="section-head__aside">누르면 파일 목록</span></div>
<ul class="row-list row-list--compact">
{%- for s in srcs -%}
{%- assign s_prefix = "/assets/code/lecture/" | append: s.dir | append: "/" -%}
{%- assign s_files = site.static_files | where_exp: "f", "f.path contains s_prefix" -%}
{%- assign s_range = site.data.lecture_dates[s.dir] -%}
<li><button type="button" class="row code-popup-trigger" aria-haspopup="dialog" data-dir="lecture/{{ s.dir }}" title="{{ s.desc | escape }}"><span class="row__date">{{ s.dir }}</span><span class="row__main"><span class="row__title">{{ s.title }}</span></span><span class="row__aside">{% if s_range %}{{ s_range.start | date: "%-m.%-d" }}{% if s_range.end != s_range.start %} – {{ s_range.end | date: "%-m.%-d" }}{% endif %} · {% endif %}{{ s_files.size }}개 ▸</span></button></li>
{%- endfor -%}
</ul>
{%- for s in srcs -%}
{%- assign s_dir = "lecture/" | append: s.dir -%}
{%- include code-popup.html dir=s_dir trigger=false -%}
{%- endfor -%}
</div>
{%- endif -%}
</section>
{%- endfor -%}

<script>
(function () {
  var tabs = document.querySelectorAll('.stages .stage');
  var panels = document.querySelectorAll('.module-panel');
  tabs.forEach(function (tab) {
    tab.addEventListener('click', function () {
      var target = tab.getAttribute('data-tab');
      tabs.forEach(function (t) {
        var on = t === tab;
        t.classList.toggle('is-active', on);
        t.setAttribute('aria-selected', on ? 'true' : 'false');
      });
      panels.forEach(function (p) {
        var was = p.hidden;
        p.hidden = p.getAttribute('data-panel') !== target;
        if (was && !p.hidden && window.swapIn) window.swapIn(p);
      });
    });
  });
  // 방향키·Home·End로 탭 이동 (홈 아카이브 탭과 같은 동작)
  tabs.forEach(function (tab, i) {
    tab.addEventListener('keydown', function (e) {
      var n = tabs.length, j = { ArrowRight: (i + 1) % n, ArrowDown: (i + 1) % n, ArrowLeft: (i - 1 + n) % n, ArrowUp: (i - 1 + n) % n, Home: 0, End: n - 1 }[e.key];
      if (j === undefined) return;
      e.preventDefault(); tabs[j].click(); tabs[j].focus();
    });
  });
  // /cloud/#m3 처럼 주소로 모듈을 바로 연다(홈 로드맵 링크)
  var m = /^#m(\d)$/.exec(location.hash), t = m && document.querySelector('.stages .stage[data-tab="m' + m[1] + '"]');
  if (t) t.click();
})();
</script>
