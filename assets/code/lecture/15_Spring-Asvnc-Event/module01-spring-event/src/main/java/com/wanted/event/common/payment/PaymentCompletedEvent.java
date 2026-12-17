package com.wanted.event.common.payment;

/* comment.
 *   결제 컨텍스트가 다른 컨텍스트(수강, 알림)에게 알려 주는 이벤트
 *   - 보드의 도메인 이벤트 "결제 완료됨" 은 결제 컨텍스트 안에서 일어난 DB 변경(결제 INSERT)이다.
 *   - 그 사실을 다른 컨텍스트가 알아야 할 때만 이렇게 이벤트 객체로 만들어 발행한다.
 *   - 받는 쪽에 필요한 값만 담는다. (엔티티를 그대로 넘기면 다른 컨텍스트가 결제의 내부 구조에 묶인다.)
 *  */
public record PaymentCompletedEvent(Long paymentId, Long enrollmentId, int amount) {
}
