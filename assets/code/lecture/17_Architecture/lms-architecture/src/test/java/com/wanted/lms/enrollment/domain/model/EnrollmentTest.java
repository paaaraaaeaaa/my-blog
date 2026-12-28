package com.wanted.lms.enrollment.domain.model;

import com.wanted.lms.global.domain.DomainRuleViolationException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnrollmentTest {

    private static final Instant NOW = Instant.parse("2026-12-28T01:00:00Z");

    @Test
    void 신청한_수강은_승인할_수_있다() {
        Enrollment enrollment = Enrollment.apply(2L, 1L, NOW);

        enrollment.approve();

        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.APPROVED);
    }

    @Test
    void 같은_결제_이벤트가_두_번_와도_두_번_바뀌지_않는다() {
        Enrollment enrollment = Enrollment.apply(2L, 1L, NOW);
        enrollment.reject();

        assertThatThrownBy(enrollment::reject).isInstanceOf(DomainRuleViolationException.class);
        assertThatThrownBy(enrollment::approve).isInstanceOf(DomainRuleViolationException.class);
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.REJECTED);
    }
}
