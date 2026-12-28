package com.wanted.lms.global.domain;

import java.time.Instant;

/* comment.
 *   [보드의 주황 스티커] 도메인 이벤트 : 이미 일어난 중요한 사실. 이름은 과거형이다. (결제 완료됨 = PaymentCompletedEvent)
 *     커맨드(파랑) : 해 달라는 요청. 실패할 수 있다. (결제하기)
 *     이벤트(주황) : 이미 일어난 결과. 되돌릴 수 없다. (결제 완료됨)
 *   주황 스티커가 모두 클래스가 되지는 않는다. 다른 곳(다른 컨텍스트, 후속 작업)이 반응하는 것만 이벤트 클래스로 만든다.
 *   (수강 승인됨은 지금 반응하는 곳이 없어 상태 APPROVED 로만 남긴다. 학습 활동 컨텍스트가 생기면 그때 이벤트로 만든다.)
 *  */
public interface DomainEvent {

    Instant occurredAt();
}
