package com.wanted.lms.payment.domain.model;

import com.wanted.lms.global.domain.DomainEvent;
import com.wanted.lms.global.domain.DomainRuleViolationException;
import com.wanted.lms.payment.domain.event.PaymentCompletedEvent;
import com.wanted.lms.payment.domain.event.PaymentFailedEvent;
import com.wanted.lms.payment.domain.event.PaymentStartedEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/* comment.
 *   [보드 7단계] 결제 컨텍스트의 결제 애그리거트(AR).
 *   결제가 아는 수강은 id(enrollmentId) 하나뿐이다. 수강의 상태, 강좌는 모른다. (다른 컨텍스트의 모델을 들고 오지 않는다.)
 *
 *   도메인 이벤트는 여기서 "기록" 만 한다. (domainEvents)
 *     발행은 Application Service 가 저장한 뒤에 한다. 도메인은 Spring 의 ApplicationEventPublisher 를 모른다.
 *     저장이 실패했는데 이벤트만 나가면, 없는 결제에 수강이 승인되는 일이 생긴다.
 *  */
public class Payment {

    private final Long id;
    private final Long enrollmentId;
    private final int amount;
    private PaymentStatus status;
    private String failureReason;
    private final Instant startedAt;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    private Payment(Long id, Long enrollmentId, int amount, PaymentStatus status, String failureReason, Instant startedAt) {
        if (enrollmentId == null) {
            throw new DomainRuleViolationException("결제할 수강이 있어야 합니다.");
        }
        if (amount <= 0) {
            throw new DomainRuleViolationException("결제 금액은 0원보다 커야 합니다.");
        }
        this.id = id;
        this.enrollmentId = enrollmentId;
        this.amount = amount;
        this.status = status;
        this.failureReason = failureReason;
        this.startedAt = startedAt;
    }

    /* [보드] 결제하기 -> 결제 시작됨 */
    public static Payment start(Long enrollmentId, int amount, Instant now) {
        Payment payment = new Payment(null, enrollmentId, amount, PaymentStatus.STARTED, null, now);
        payment.domainEvents.add(new PaymentStartedEvent(enrollmentId, now));
        return payment;
    }

    public static Payment restore(Long id, Long enrollmentId, int amount, PaymentStatus status, String failureReason, Instant startedAt) {
        return new Payment(id, enrollmentId, amount, status, failureReason, startedAt);
    }

    /* [보드] 결제 시스템 -> 결제 완료됨 */
    public void complete(Instant now) {
        ensureStarted();
        this.status = PaymentStatus.COMPLETED;
        domainEvents.add(new PaymentCompletedEvent(id, enrollmentId, now));
    }

    /* [보드] 결제 시스템 -> 결제 실패됨 */
    public void fail(String reason, Instant now) {
        ensureStarted();
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason;
        domainEvents.add(new PaymentFailedEvent(id, enrollmentId, reason, now));
    }

    private void ensureStarted() {
        if (status != PaymentStatus.STARTED) {
            throw new DomainRuleViolationException("결제 중인 결제만 끝낼 수 있습니다. (지금 : " + status.label() + ")");
        }
    }

    /* 기록해 둔 이벤트를 꺼내 준다. 꺼내면 비운다. (같은 이벤트를 두 번 발행하지 않는다.) */
    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    public Long getId() {
        return id;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public int getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getStartedAt() {
        return startedAt;
    }
}
