package com.wanted.lms.payment.domain.model;

/* comment.
 *   결제 상태 (VO)
 *     STARTED   : 결제 시작됨 - 결제 시스템의 답을 기다린다.
 *     COMPLETED : 결제 완료됨
 *     FAILED    : 결제 실패됨
 *  */
public enum PaymentStatus {

    STARTED("결제 중"),
    COMPLETED("결제 완료"),
    FAILED("결제 실패");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
