// =====================================================================
// 알람 훈련용 부하 (module04 2부) : 알람이 바로 울리는 상황을 만든다. (docs/k6.md 8절, docs/grafana-alert-slack.md)
//   한계를 재는 것은 lms.js (module03 과 같은 파일). 이 스크립트는 그 숫자로 정한 알람이 정말 울리는지 확인한다.
// 실행 (모듈 폴더에서) :
//   k6 run k6\alert.js                      평소 트래픽 : 수강생 5명이 30분. 행동 로그를 남긴다. (로그 대시보드)
//   k6 run -e CASE=fail k6\alert.js         ① 결제 성공률 하락 : 결제 시스템 거절 모드를 10초에 켜고 3분 뒤 스스로 끈다.
//   k6 run -e CASE=slow k6\alert.js         ② 결제가 밀린다 : 20명이 한꺼번에 결제한다. (큐가 10 을 넘지만 거절은 없다.)
//   k6 run -e CASE=overload k6\alert.js     ③ 서버 오류 로그 → ② : 40명이 한꺼번에 결제한다. (큐가 넘쳐 거절된다.)
//   알람마다 언제 올지(강사 PC 에서 잰 값)를 시작할 때 터미널에 보여 준다. 다른 CASE 를 켤 때는 앞의 것을 Ctrl + C 로 멈춘다.
// 실행 전 sql/lms-observability-script.sql 로 DB 를 초기화한다. (강좌 6 ~ 10번이 없으면 시작하자마자 멈춘다.)
// =====================================================================
import http from 'k6/http';
import exec from 'k6/execution';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const COURSE_IDS = [6, 7, 8, 9, 10];   // 정원이 큰 온라인 강좌 (sql/lms-observability-script.sql)
const BANNER = 9;                      // 메인 배너에 걸린 강좌

// 수업용 이야기 (로그 대시보드 3줄 "강좌별" 표에서 찾는다.)
//   9번은 메인 배너에 걸려 있어 조회는 가장 많은데, 보고 나서 80% 가 그냥 나간다. (다른 강좌는 30%)
//   메트릭(초당 요청)으로는 보이지 않고, 행동 로그를 강좌별로 세야 보인다. -> "소개 페이지 · 가격을 점검한다" 는 결정
const LEAVE = { [BANNER]: 0.8, other: 0.3 };

const CASES = {
  traffic: {
    title: '평소 트래픽 : 수강생 5명, 30분',
    users: { executor: 'constant-vus', vus: 5, duration: '30m' },
    leave: true,
    expect: ['알람은 울리지 않는다. 행동 로그가 쌓인다. (로그 대시보드 3줄)'],
  },
  fail: {
    title: '① 결제 성공률 하락 : 수강생 5명 + 10초에 결제 시스템 거절 모드 켜기, 3분 10초에 끄기',
    users: { executor: 'constant-vus', vus: 5, duration: '8m30s' },
    leave: true,
    expect: ['1분 45초쯤 [장애] 결제 성공률 하락 (켠 뒤 30초면 90% 아래 + Pending 1분 + 묶기 10초)',
             '7분 40초쯤 [장애] 한 번 더 (Repeat interval 5m : 아직 해결되지 않았다.)',
             '8분 40초쯤 [해결] 결제 성공률 하락 (끈 뒤 5분 30초 : 실패가 "최근 5분" 창에서 빠져나가야 한다.)'],
  },
  slow: {
    title: '② 결제가 밀린다 : 20명이 한꺼번에, 5분',
    users: { executor: 'constant-vus', vus: 20, duration: '5m' },
    leave: false,
    expect: ['2분쯤 [장애] 결제가 밀린다 (큐 12 안팎, 거절은 없다. 결제 성공률은 그대로다.)',
             '끝나고 1분 안에 [해결] 결제가 밀린다'],
  },
  overload: {
    title: '③ 서버 오류 로그 → ② 결제가 밀린다 : 40명이 한꺼번에, 3분',
    users: { executor: 'constant-vus', vus: 40, duration: '3m' },
    leave: false,
    expect: ['30초 안에 [장애] 서버 오류 로그 (큐 20 이 넘쳐 결제하기가 500, ERROR TaskRejectedException)',
             '1분 30초쯤 [장애] 결제가 밀린다',
             '끝나고 15초쯤 [해결] 결제가 밀린다',
             '끝나고 5분쯤 [해결] 서버 오류 로그 (최근 5분 ERROR 가 0 이 되어야 한다.)'],
  },
};
const CASE = __ENV.CASE || 'traffic';
const C = CASES[CASE];
if (!C) throw new Error(`CASE 는 ${Object.keys(CASES).join(', ')} 중 하나다. (지금 : ${CASE})`);

export const options = {
  scenarios: {
    users: { ...C.users, exec: 'user' },
    // fail : 결제 시스템 거절 모드를 정해진 시각에 켜고 끈다. (alert.http 2 · 2-3 을 사람 대신 누른다.)
    ...(CASE === 'fail' ? { chaos: { executor: 'shared-iterations', vus: 1, iterations: 1, startTime: '10s',
                                     maxDuration: '4m', exec: 'chaos' } } : {}),
  },
};

const failMode = (on) => http.put(`${BASE_URL}/payment-gateway/fail-mode?enabled=${on}`, null, { tags: { name: 'fail-mode' } });

// 시작 전 확인 : 서버가 켜져 있고 강좌 6 ~ 10번이 있나? 없으면 결제가 한 번도 시도되지 않으니 바로 멈춘다.
export function setup() {
  const r = http.get(`${BASE_URL}/courses/${COURSE_IDS[0]}`);
  if (r.status === 0) exec.test.abort(`서버(${BASE_URL})에 연결할 수 없다. 앱을 먼저 켠다.`);
  if (r.status === 404) exec.test.abort('강좌 6 ~ 10번이 없다. sql/lms-observability-script.sql 로 DB 를 초기화하고 다시 실행한다.');
  if (CASE === 'fail') failMode(false);   // 앞에서 켜 둔 채 끝났을 수도 있다.
  console.log(`\n[${CASE}] ${C.title}\n${C.expect.map((e) => `  예상 : ${e}`).join('\n')}\n`);
}

export function chaos() {
  failMode(true);
  console.log('결제 시스템 거절 모드 켬 -> 결제가 실패한다. (WARN 결제 실패됨)');
  sleep(180);
  failMode(false);
  console.log('결제 시스템 거절 모드 끔 -> 성공률이 회복된다. [해결] 은 5분쯤 뒤');
}

// 끝나면 한 번 더 끈다. 중간에 Ctrl + C 로 멈췄다면 alert.http 2-3 으로 꺼졌는지 확인한다.
export function teardown() {
  if (CASE === 'fail') failMode(false);
}

const pick = () => COURSE_IDS[Math.floor(Math.random() * COURSE_IDS.length)];

// 가상 사용자 하나 = 수강생 한 명. 목록 → 둘러보기 → 고른 강좌 → (나가거나) 신청 → 결제 → 결과
export function user() {
  // X-User-Id : 로그인을 흉내 낸다. 서버가 모든 로그에 userId 로 남긴다. (실제 서비스는 토큰을 보내고 서버가 꺼낸다.)
  const p = (name) => ({ headers: { 'X-User-Id': `user-${__VU}` }, tags: { name } });

  check(http.get(`${BASE_URL}/courses`, p('GET /courses')), { '강좌 목록 200': (r) => r.status === 200 });
  sleep(1);
  // 둘러보기 : 메인 배너 강좌를 자주 누른다.
  http.get(`${BASE_URL}/courses/${Math.random() < 0.5 ? BANNER : pick()}`, p('GET /courses/{id}'));
  // 고른 강좌 : 수강생마다 좋아하는 강좌가 있다. (70%) -> 수강생 × 강좌 표에 패턴이 생긴다.
  const courseId = Math.random() < 0.7 ? COURSE_IDS[__VU % COURSE_IDS.length] : pick();
  check(http.get(`${BASE_URL}/courses/${courseId}`, p('GET /courses/{id}')), { '강좌 조회 200': (r) => r.status === 200 });
  sleep(1);
  // 보기만 하고 나간다. (부하를 거는 slow, overload 는 모두 결제한다. lms.js 로 잰 한계와 같은 조건)
  if (C.leave && Math.random() < (LEAVE[courseId] ?? LEAVE.other)) return;

  const applied = http.post(`${BASE_URL}/enrollments?courseId=${courseId}&studentName=k6-${__VU}-${__ITER}`, null,
      p('POST /enrollments'));
  if (!check(applied, { '수강 신청 201': (r) => r.status === 201 })) return;
  const paid = http.post(`${BASE_URL}/payments?enrollmentId=${applied.json('enrollmentId')}`, null, p('POST /payments'));
  if (!check(paid, { '결제하기 202': (r) => r.status === 202 })) return;   // 큐가 넘치면 500 (overload)
  // 결과가 나올 때까지 1초마다 본다. (결제 결과 화면을 새로 고치는 수강생)
  for (let i = 0; i < 60; i++) {
    sleep(1);
    const status = http.get(`${BASE_URL}/payments/${paid.json('paymentId')}`, p('GET /payments/{id}')).json('status');
    if (status !== 'REQUESTED') {
      check(status, { '결제 완료': (s) => s === 'COMPLETED' });
      return;
    }
  }
}
