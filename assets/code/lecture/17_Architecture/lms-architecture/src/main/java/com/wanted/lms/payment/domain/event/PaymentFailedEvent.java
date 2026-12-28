package com.wanted.lms.payment.domain.event;

import com.wanted.lms.global.domain.DomainEvent;

import java.time.Instant;

/* comment.
 *   [보드] 결제 실패됨. 결제가 밖(수강 관리)에 알리는 사실이다. -> 수강 관리 : 수강 거부하기
 *  */
public record PaymentFailedEvent(Long paymentId, Long enrollmentId, String reason, Instant occurredAt) implements DomainEvent {
}
