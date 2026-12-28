package com.wanted.lms.payment.domain.model;

import com.wanted.lms.global.domain.DomainRuleViolationException;
import com.wanted.lms.payment.domain.event.PaymentCompletedEvent;
import com.wanted.lms.payment.domain.event.PaymentFailedEvent;
import com.wanted.lms.payment.domain.event.PaymentStartedEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/* comment.
 *   도메인 테스트 : 이벤트가 "기록" 되는지 본다. 발행(Spring)은 도메인의 일이 아니라서 Spring 없이 확인할 수 있다.
 *   TODO 7 을 쓰면 초록이 된다.
 *  */
class PaymentTest {

    private static final Instant NOW = Instant.parse("2026-12-28T01:00:00Z");

    @Test
    void 결제하기는_결제_시작됨을_기록한다() {
        Payment payment = Payment.start(7L, 70000, NOW);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.STARTED);
        assertThat(payment.pullDomainEvents()).containsExactly(new PaymentStartedEvent(7L, NOW));
        assertThat(payment.pullDomainEvents()).as("꺼내면 비운다").isEmpty();
    }

    @Test
    void 결제_완료됨을_기록한다() {
        Payment payment = Payment.restore(1L, 7L, 70000, PaymentStatus.STARTED, null, NOW);

        payment.complete(NOW);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        assertThat(payment.pullDomainEvents()).containsExactly(new PaymentCompletedEvent(1L, 7L, NOW));
    }

    @Test
    void 결제_실패됨을_사유와_함께_기록한다() {
        Payment payment = Payment.restore(1L, 7L, 1500000, PaymentStatus.STARTED, null, NOW);

        payment.fail("한도 초과", NOW);

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(payment.getFailureReason()).isEqualTo("한도 초과");
        assertThat(payment.pullDomainEvents()).containsExactly(new PaymentFailedEvent(1L, 7L, "한도 초과", NOW));
    }

    @Test
    void 끝난_결제는_다시_끝낼_수_없다() {
        Payment payment = Payment.restore(1L, 7L, 70000, PaymentStatus.COMPLETED, null, NOW);

        assertThatThrownBy(() -> payment.complete(NOW)).isInstanceOf(DomainRuleViolationException.class);
        assertThatThrownBy(() -> payment.fail("x", NOW)).isInstanceOf(DomainRuleViolationException.class);
        assertThat(payment.pullDomainEvents()).isEmpty();
    }
}
