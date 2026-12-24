package com.wanted.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/* comment.
 *   module04. Loki · 알람 - 로그를 데이터로 쓰고, 임계점을 넘으면 Slack 으로 (http/loki.http, http/alert.http)
 *   [1부 로그 (2일차)] 로그를 JSON 한 줄로 만들어 Loki 로 보낸다. (logback-spring.xml)
 *     log.atInfo().addKeyValue("event", "결제 완료됨") -> {"event":"결제 완료됨", ...}
 *   행동 로그 : 누가(userId, 가명) 무엇을(event) 어떤 강좌에(courseId)
 *     요청마다 requestId(서버가 만든 UUID, 요청 하나)와 userId(인증이 정한 가명 ID, 사람)를 모든 로그에 붙인다. (log/UserContextInterceptor)
 *     강좌 조회됨 -> 수강 신청됨 -> 결제 시작됨 -> 결제 완료됨 / 결제 실패됨
 *     장애 원인 찾기, 한 사람 · 한 결제 따라가기, 퍼널 · 전환율, AI 추천의 학습 데이터로 쓴다. (docs/logql.md, docs/behavior-log.md)
 *     실제 서비스는 학습 데이터를 Loki 가 아니라 이벤트 저장소(이벤트 전용 테이블)에 따로 쌓는다. (docs/behavior-log.md 6 · 7절)
 *   수강생 이름 같은 개인정보는 로그에 남기지 않는다. 식별자(enrollmentId, paymentId)만 남기고 이름은 DB 에서 찾는다.
 *   로그 설계 : ① 레벨 = 중요도, ② key = 거르고 세는 이름, ③ 필터링 = 라벨로 좁히고 필드로 거른다. (logback-spring.xml 맨 위, TODO 마다 [로그 설계])
 *   [2부 알람 (3일차)] 새로 쓰는 코드가 없다. k6 로 한계를 재고(k6/lms.js), 그 값을 근거로 임계점을 정해
 *     Grafana 알람 -> Slack 을 만들고 k6/alert.js 로 울려 본다. 알람이 오면 대시보드 -> 로그 -> DB 로 판단하고 대응한다. (docs/grafana-alert-slack.md)
 *   이번 모듈에서 더한 것은 [module04] 로 표시했다.
 *  */
@EnableAsync
@SpringBootApplication
public class Module04LokiAlertApplication {

    public static void main(String[] args) {
        SpringApplication.run(Module04LokiAlertApplication.class, args);
    }
}
