package com.wanted.lms.payment.domain.event;

import com.wanted.lms.global.domain.DomainEvent;

import java.time.Instant;

/* comment.
 *   [보드] 결제 시작됨. 결제 컨텍스트 안에서만 쓴다. -> 결제 시스템을 부른다. (PaymentStartedEventHandler)
 *   결제 id 대신 수강 id 를 담는다. 이 이벤트는 저장하기 전(id 가 없을 때)에 기록되고, 수강 한 건에 결제는 하나뿐이라 수강 id 로 결제를 찾는다.
 *   이벤트에는 받는 쪽에 필요한 최소한의 값만 담는다.
 *  */
public record PaymentStartedEvent(Long enrollmentId, Instant occurredAt) implements DomainEvent {
}
