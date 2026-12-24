// =====================================================================
// k6 결과를 한글로 정리한다. (docs/k6.md 4절)
//   터미널 : 한글 요약 (단계별 SLO 판정)
//   파일   : k6/results/<이름>.html - 단계별 판정 표와 그래프 (인터넷 없이 브라우저로 열린다.)
// lms.js 의 handleSummary 가 테스트가 끝날 때 한 번 부른다.
// =====================================================================

// 단계별 SLO 를 판정할 메트릭 이름. lms.js 의 thresholds 도 이 이름으로 만든다. (step 태그 = 동시 사용자 수)
export const sloKeys = (step) => ({
  payment: `lms_payment_result_time{step:${step}}`,
  failed: `http_req_failed{step:${step}}`,
  list: `http_req_duration{name:GET /courses,step:${step}}`,
});

const ms = (v) => (v < 1000 ? `${Math.round(v)}ms` : `${Number((v / 1000).toFixed(2))}초`);
const pct = (v) => `${(v * 100).toFixed(1)}%`;
const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
const pad = (n) => String(n).padStart(2, '0');

// 단계 하나의 판정 : 항목마다 { value, ok }. 그 단계에 값이 없으면(단계까지 가지 않았다) null
function judge(metrics, key, stat) {
  const m = metrics[key];
  const empty = m && (m.type === 'rate' ? m.values.passes + m.values.fails === 0 : m.values.count === 0);
  if (!m || empty || m.values[stat] === undefined) return null;
  return { value: m.values[stat], ok: Object.values(m.thresholds || {}).every((t) => t.ok) };
}

function stepRows(metrics, steps) {
  return steps.map((s) => {
    const k = sloKeys(s);
    const items = { payment: judge(metrics, k.payment, 'p(95)'), failed: judge(metrics, k.failed, 'rate'), list: judge(metrics, k.list, 'p(95)') };
    const measured = Object.values(items).filter(Boolean);
    return { step: s, ...items, ok: measured.length ? measured.every((i) => i.ok) : null };
  });
}

// 가로 막대 그래프 (SVG). rows = [{ label, value, color }], line = 기준선 값
function bars(rows, { format, line, lineLabel } = {}) {
  const W = 720, L = 190, H = 30, top = line ? 22 : 6;
  const max = Math.max(...rows.map((r) => r.value), line || 0) * 1.15 || 1;
  const x = (v) => L + (v / max) * (W - L - 90);
  let svg = `<svg width="${W}" height="${top + rows.length * H + 6}" xmlns="http://www.w3.org/2000/svg">`;
  rows.forEach((r, i) => {
    const y = top + i * H;
    svg += `<text x="${L - 8}" y="${y + 19}" text-anchor="end">${esc(r.label)}</text>`
         + `<rect x="${L}" y="${y + 5}" width="${Math.max(x(r.value) - L, 1)}" height="20" rx="3" fill="${r.color || '#5b8def'}"/>`
         + `<text x="${x(r.value) + 6}" y="${y + 19}">${format(r.value)}</text>`;
  });
  if (line) {
    svg += `<line x1="${x(line)}" x2="${x(line)}" y1="14" y2="${top + rows.length * H}" stroke="#d33" stroke-dasharray="5 4"/>`
         + `<text x="${x(line)}" y="11" text-anchor="middle" fill="#d33">${esc(lineLabel)}</text>`;
  }
  return svg + '</svg>';
}

// 확인(check) 결과 : 성공(초록) / 실패(빨강) 를 쌓은 막대
function checkBars(checks) {
  const W = 720, L = 190, H = 30, max = Math.max(...checks.map((c) => c.passes + c.fails)) || 1;
  const w = (n) => (n / max) * (W - L - 150);
  let svg = `<svg width="${W}" height="${checks.length * H + 6}" xmlns="http://www.w3.org/2000/svg">`;
  checks.forEach((c, i) => {
    const y = i * H;
    svg += `<text x="${L - 8}" y="${y + 19}" text-anchor="end">${esc(c.name)}</text>`
         + `<rect x="${L}" y="${y + 5}" width="${w(c.passes)}" height="20" fill="#3aa757"/>`
         + `<rect x="${L + w(c.passes)}" y="${y + 5}" width="${w(c.fails)}" height="20" fill="#d33"/>`
         + `<text x="${L + w(c.passes) + w(c.fails) + 6}" y="${y + 19}">성공 ${c.passes} / 실패 ${c.fails}</text>`;
  });
  return svg + '</svg>';
}

export function report(data, { name, steps, slo }) {
  const m = data.metrics;
  const v = (metric, stat) => (m[metric] ? m[metric].values[stat] : 0);
  const now = new Date();
  const endedAt = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`;
  const sec = Math.round(data.state.testRunDurationMs / 1000);
  const file = `k6/results/${name}.html`;
  const rows = stepRows(m, steps);

  // 결론 : 처음 어긴 단계 바로 앞까지가 SLO 를 지킨 동시 사용자
  const measured = rows.filter((r) => r.ok !== null);
  const firstFail = measured.find((r) => !r.ok);
  const lastOk = firstFail ? measured.filter((r) => r.step < firstFail.step).pop() : measured[measured.length - 1];
  const reason = (r) => [r.payment && !r.payment.ok && `결제 결과 p95 ${ms(r.payment.value)}`,
    r.failed && !r.failed.ok && `실패 ${pct(r.failed.value)}`, r.list && !r.list.ok && `목록 p95 ${ms(r.list.value)}`].filter(Boolean).join(', ');
  const conclusion = !measured.length ? '단계 값으로 유지한 구간이 없어 판정하지 못했다.'
    : `${lastOk ? `${lastOk.step}명까지 SLO 를 지켰다.` : `${measured[0].step}명부터 SLO 를 어겼다.`}`
      + (firstFail ? ` ${firstFail.step}명에서 처음 어겼다. (${reason(firstFail)})` : measured.length < rows.length ? ' 값이 있는 단계는 모두 지켰다.' : ' 모든 단계에서 지켰다.');

  const facts = [
    ['테스트', `${name} (${Math.floor(sec / 60)}분 ${sec % 60}초, ${endedAt} 끝남)`],
    ['동시 사용자 단계', `${steps.join(' → ')}명 (최대 ${v('vus_max', 'max')}명)`],
    ['보낸 요청', `${v('http_reqs', 'count')}건 (평균 초당 ${v('http_reqs', 'rate').toFixed(1)}건)`],
    ['실패한 요청 (전체)', pct(v('http_req_failed', 'rate'))],
    ['결과를 확인한 결제', `${v('lms_payment_result_time', 'count')}건`],
  ];

  const cell = (j, fmt) => (j ? `<span class="${j.ok ? 'ok' : 'ng'}">${j.ok ? '✓' : '✗'} ${fmt(j.value)}</span>` : '-');
  const stepTable = `<table><tr><th>동시 사용자</th><th>결제 결과 p95 (&lt; ${ms(slo.payment)})</th><th>실패율 (&lt; ${pct(slo.failed)})</th><th>강좌 목록 p95 (&lt; ${ms(slo.list)})</th><th>판정</th></tr>
${rows.map((r) => `<tr><td>${r.step}명</td><td>${cell(r.payment, ms)}</td><td>${cell(r.failed, pct)}</td><td>${cell(r.list, ms)}</td>
<td class="${r.ok ? 'ok' : 'ng'}">${r.ok === null ? '값 없음' : r.ok ? 'SLO 지킴' : 'SLO 어김'}</td></tr>`).join('')}</table>`;

  // 요청별 응답 시간 : thresholds 에 적은 http_req_duration{name:...} 마다 하나 (단계 구분 없이 테스트 전체)
  const requests = Object.keys(m).filter((k) => /^http_req_duration\{name:[^,]+\}$/.test(k))
    .map((k) => ({ label: k.slice('http_req_duration{name:'.length, -1), value: m[k].values['p(95)'] }))
    .sort((a, b) => a.label.localeCompare(b.label));
  const paySteps = rows.filter((r) => r.payment).map((r) => ({ label: `${r.step}명`, value: r.payment.value, color: r.payment.ok ? '#5b8def' : '#d33' }));
  const failSteps = rows.filter((r) => r.failed).map((r) => ({ label: `${r.step}명`, value: r.failed.value, color: r.failed.ok ? '#5b8def' : '#d33' }));

  const html = `<!DOCTYPE html><html lang="ko"><head><meta charset="utf-8"><title>k6 결과 : ${esc(name)}</title>
<style>body{font-family:'Malgun Gothic',sans-serif;max-width:780px;margin:24px auto;color:#222}h1{font-size:22px}h2{font-size:17px;margin-top:28px;border-left:4px solid #5b8def;padding-left:8px}
table{border-collapse:collapse;width:100%}td,th{border-bottom:1px solid #ddd;padding:6px 8px;text-align:left}svg text{font-size:13px;font-family:inherit}.ok{color:#3aa757}.ng{color:#d33}p.note{color:#666;font-size:13px}p.big{font-size:17px;font-weight:bold}</style></head><body>
<h1>k6 부하 테스트 결과 : ${esc(name)}</h1>
<p class="big">${esc(conclusion)}</p>
<table>${facts.map(([k, val]) => `<tr><th>${k}</th><td>${esc(val)}</td></tr>`).join('')}</table>
<h2>단계별 SLO 판정</h2>
${stepTable}
<p class="note">단계 값으로 유지한 동안(동시 사용자가 정확히 그 수일 때) 시작한 요청만 센다. 늘리거나 줄이는 중의 요청은 빠진다.</p>
${paySteps.length ? `<h2>결제하기 → 결과 확인 시간 p95 (수강생이 기다린 시간)</h2>
${bars(paySteps, { format: ms, line: slo.payment, lineLabel: `SLO ${ms(slo.payment)}` })}
<p class="note">결제 시스템 응답이 3초이고 k6 는 1초마다 결과를 확인하므로 3 ~ 4초가 정상이다. 그보다 길어진 만큼은 @Async 큐에서 기다린 시간이다.</p>` : ''}
${failSteps.length ? `<h2>실패한 요청 비율</h2>
${bars(failSteps, { format: pct, line: slo.failed, lineLabel: `SLO ${pct(slo.failed)}` })}
<p class="note">결제하기가 500 이면 스레드 8개와 큐 20 이 모두 차서 거절된 것이다. (TaskRejectedException, Loki 의 ERROR 로그)</p>` : ''}
<h2>요청별 응답 시간 (p95, 테스트 전체)</h2>
${bars(requests, { format: ms })}
<p class="note">요청 100개 중 95번째로 느린 시간. 조회는 빠른데 결제 결과만 느리다면 서버 전체가 아니라 결제 스레드 풀이 병목이다.</p>
<h2>확인(check) 결과</h2>
${checkBars(data.root_group.checks)}
<p class="note">시간에 따른 변화(몇 분째부터 느려졌나)는 Grafana LMS 운영 대시보드의 6줄 (부하 테스트, 눌러서 펼친다)에서 본다.</p>
</body></html>`;

  const line = (r) => `  ${r.step}명 : ${r.ok === null ? '값 없음' : r.ok ? '✓ 지킴' : '✗ 어김'}`
    + `  결제 결과 p95 ${r.payment ? ms(r.payment.value) : '-'}, 실패 ${r.failed ? pct(r.failed.value) : '-'}, 목록 p95 ${r.list ? ms(r.list.value) : '-'}`;
  const text = ['', `==== k6 결과 : ${name} ====`, ...facts.map(([k, val]) => `${k} : ${val}`),
    `단계별 SLO (결제 결과 p95 < ${ms(slo.payment)}, 실패 < ${pct(slo.failed)}, 목록 p95 < ${ms(slo.list)}) :`,
    ...rows.map(line), `결론 : ${conclusion}`, `보고서 : ${file}`, ''].join('\n');

  return { stdout: text, [file]: html };
}
