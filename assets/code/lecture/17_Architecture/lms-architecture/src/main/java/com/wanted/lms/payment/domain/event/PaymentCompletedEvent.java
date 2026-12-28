package com.wanted.lms.payment.domain.event;

import com.wanted.lms.global.domain.DomainEvent;

import java.time.Instant;

/* comment.
 *   [보드] 결제 완료됨. 결제가 밖(수강 관리)에 알리는 사실이다. -> 수강 관리 : 수강 승인하기
 *   이 record 는 결제가 공개한 약속(Published Language)이다. 다른 컨텍스트가 이 클래스를 알아도 되는 까닭이다.
 *   그래서 필드를 바꾸면 듣는 쪽이 깨진다. 이벤트는 신중하게 고친다.
 *  */
public record PaymentCompletedEvent(Long paymentId, Long enrollmentId, Instant occurredAt) implements DomainEvent {
}
