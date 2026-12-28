package com.wanted.lms.payment.application.usecase;

import com.wanted.lms.payment.domain.model.Payment;

/* 조회 결과의 모양 (Read Model) */
public record PaymentView(Long paymentId, Long enrollmentId, int amount, String status, String statusLabel, String failureReason) {

    public static PaymentView from(Payment payment) {
        return new PaymentView(payment.getId(), payment.getEnrollmentId(), payment.getAmount(),
                payment.getStatus().name(), payment.getStatus().label(), payment.getFailureReason());
    }
}
