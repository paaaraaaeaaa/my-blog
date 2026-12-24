// =====================================================================
// LMS 부하 테스트 : 동시 사용자를 단계별로 늘리며, 몇 명까지 SLO 를 지키는지 본다. (docs/k6.md)
// 실행 (모듈 폴더에서. IntelliJ 터미널을 열면 이 폴더다.) :
//   k6 run k6\lms.js
//   동시 사용자(가상 사용자, VU) 5 → 10 → 20 → 40명. 단계마다 30초 동안 늘리고 1분 30초 유지한다. (모두 8분 30초)
// 결과 : 터미널에 한글 요약, k6\results\lms.html 에 단계별 SLO 판정 표와 그래프 (report.js)
//   설정을 바꿔 다시 잴 때는 이름을 바꾼다 : k6 run -e REPORT=max16 k6\lms.js  ->  k6\results\max16.html
// 대시보드가 움직이게 트래픽만 켜 둘 때 (단계 없이 5명이 30분) : k6 run --vus 5 --duration 30m k6\lms.js
// 결과를 Prometheus 로 보내기 : docs/k6.md 5절
// 부하 테스트를 할 때마다 sql/lms-observability-script.sql 로 DB 를 초기화한다.
// =====================================================================
import http from 'k6/http';
import exec from 'k6/execution';
import { check, sleep } from 'k6';
import { Trend } from 'k6/metrics';
import { report, sloKeys } from './report.js';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const COURSE_IDS = [6, 7, 8, 9, 10];   // 정원이 큰 온라인 강좌 (sql/lms-observability-script.sql)

// ---------------------------------------------------------------------
// 점진적 과부하 : 동시 사용자 단계 (예측은 docs/k6.md 1절)
//   수강생 한 명이 한 바퀴(목록 → 강좌 → 신청 → 결제 → 결과)에 6초쯤 쓴다. 결제는 그중 한 번.
//   스레드 4개는 초당 1.3건 = 8명쯤까지, 스레드 8개 + 큐 20 이 넘치면 거절 = 40명이면 넘친다.
// ---------------------------------------------------------------------
const STEPS = [5, 10, 20, 40];
const RAMP = '30s';     // 다음 단계로 늘리는 시간
const HOLD = '1m30s';   // 단계를 유지하는 시간. 이 동안의 값으로 판정한다.

// SLO : 단계마다 이 기준으로 판정한다.
const SLO = {
  payment: 5000,   // 결제하기 → 결과 확인 p95 5초 (수강생이 기다리는 시간)
  failed: 0.01,    // 실패한 요청 1% 미만
  list: 300,       // 강좌 목록 p95 0.3초
};

// 사용자 지표 : k6 가 기본으로 재지 않는 것을 직접 잰다. 결제하기 → 결과 확인까지 (true = 시간 지표)
const paymentResultTime = new Trend('lms_payment_result_time', true);

// 지금 동시 사용자 수가 단계 값이면 그 단계, 늘리거나 줄이는 중이면 ramp. 요청과 결과에 step 태그로 붙여 단계별로 판정한다.
const currentStep = () => (STEPS.includes(exec.instance.vusActive) ? String(exec.instance.vusActive) : 'ramp');

// 수강생마다 좋아하는 강좌가 있다. (70% 는 좋아하는 강좌) -> 행동 로그에 추천 시스템이 배울 패턴이 생긴다. (module04)
const pickCourse = () => (Math.random() < 0.7
    ? COURSE_IDS[__VU % COURSE_IDS.length]
    : COURSE_IDS[Math.floor(Math.random() * COURSE_IDS.length)]);

// ---------------------------------------------------------------------
// 가상 사용자 하나 = 수강생 한 명. 이 함수를 끝날 때까지 되풀이한다.
// ---------------------------------------------------------------------
export default function () {
  const step = currentStep();
  // X-User-Id : 로그인을 흉내 낸다. 서버가 모든 로그에 userId 로 남긴다. (module04 행동 로그)
  //   실제 서비스는 userId 가 아니라 로그인 토큰을 보내고, 서버가 인증 정보에서 userId 를 꺼낸다.
  // name 태그 : URL 에 id 가 들어가도 한 이름으로 묶는다. 묶지 않으면 강좌·결제마다 다른 요청으로 세어진다. (카디널리티)
  const params = (name) => ({ headers: { 'X-User-Id': `user-${__VU}` }, tags: { name, step } });

  // 1. 강좌 목록을 본다.
  const list = http.get(`${BASE_URL}/courses`, params('GET /courses'));
  check(list, { '강좌 목록 200': (r) => r.status === 200 });
  sleep(1);  // 생각하는 시간

  // 2. 강좌 하나를 둘러보고, 신청할 강좌를 본다. (둘러본 강좌는 신청하지 않는다. -> 행동 로그의 "보기만 한 강좌")
  http.get(`${BASE_URL}/courses/${COURSE_IDS[Math.floor(Math.random() * COURSE_IDS.length)]}`, params('GET /courses/{id}'));
  const courseId = pickCourse();
  const detail = http.get(`${BASE_URL}/courses/${courseId}`, params('GET /courses/{id}'));
  check(detail, { '강좌 조회 200': (r) => r.status === 200 });
  sleep(1);

  // 3. 수강 신청
  const applied = http.post(`${BASE_URL}/enrollments?courseId=${courseId}&studentName=k6-${__VU}-${__ITER}`, null,
      params('POST /enrollments'));
  if (!check(applied, { '수강 신청 201': (r) => r.status === 201 })) return;

  // 4. 결제하기 : 202 는 "접수했다" 는 뜻이다. 결제 시스템(3초)은 @Async 스레드에서 따로 돈다.
  const startedAt = Date.now();
  const paid = http.post(`${BASE_URL}/payments?enrollmentId=${applied.json('enrollmentId')}`, null,
      params('POST /payments'));
  if (!check(paid, { '결제하기 202': (r) => r.status === 202 })) return;   // 큐가 가득 차면 거절(500)된다.

  // 5. 결과가 나올 때까지 1초마다 조회한다. (최대 60초) 수강생이 결제 결과 화면을 새로 고치는 것과 같다.
  for (let i = 0; i < 60; i++) {
    sleep(1);
    const status = http.get(`${BASE_URL}/payments/${paid.json('paymentId')}`, params('GET /payments/{id}')).json('status');
    if (status !== 'REQUESTED') {
      paymentResultTime.add(Date.now() - startedAt, { step });
      check(status, { '결제 완료': (s) => s === 'COMPLETED' });
      return;
    }
  }
}

// ---------------------------------------------------------------------
// 부하 모양 : 단계마다 RAMP 동안 늘리고 HOLD 동안 유지한 뒤, 마지막에 0 으로 줄인다.
// 통과 기준(thresholds) = 단계별 SLO. 어긴 단계가 있으면 k6 가 실패(종료 코드 99)로 끝난다.
// 과부하 단계에서 어기는 것은 정상이다. "몇 명까지 지키나" 를 보려고 돌린다.
// ---------------------------------------------------------------------
const thresholds = {
  // 기준 없이 적어 두면 요청별 값이 따로 모인다. -> 보고서의 "요청별 응답 시간" 그래프
  'http_req_duration{name:GET /courses}': [],
  'http_req_duration{name:GET /courses/{id}}': [],
  'http_req_duration{name:POST /enrollments}': [],
  'http_req_duration{name:POST /payments}': [],
  'http_req_duration{name:GET /payments/{id}}': [],
};
for (const s of STEPS) {
  const k = sloKeys(s);
  thresholds[k.payment] = [`p(95)<${SLO.payment}`];
  thresholds[k.failed] = [`rate<${SLO.failed}`];
  thresholds[k.list] = [`p(95)<${SLO.list}`];
}

export const options = {
  stages: [...STEPS.flatMap((target) => [{ duration: RAMP, target }, { duration: HOLD, target }]), { duration: RAMP, target: 0 }],
  thresholds,
  summaryTrendStats: ['avg', 'min', 'med', 'max', 'p(90)', 'p(95)', 'count'],   // count : 단계에 값이 있었나 (보고서)
};

// 테스트가 끝나면 결과를 한글로 정리한다. (터미널 요약 + k6\results\<이름>.html)
export function handleSummary(data) {
  return report(data, { name: __ENV.REPORT || 'lms', steps: STEPS, slo: SLO });
}
