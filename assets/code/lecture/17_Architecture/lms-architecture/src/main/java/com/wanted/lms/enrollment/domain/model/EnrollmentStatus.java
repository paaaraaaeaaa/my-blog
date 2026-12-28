package com.wanted.lms.enrollment.domain.model;

/* comment.
 *   [보드 9단계] 수강 상태 (VO). 보드의 신청 · 승인 · 거부 · 포기 · 취소 가운데 이번 수업은 신청 · 승인 · 거부만 쓴다.
 *     APPLIED  : 수강 신청됨
 *     APPROVED : 수강 승인됨 (2일차 : 결제 완료됨에 반응한다.)
 *     REJECTED : 수강 거부됨 (2일차 : 결제 실패됨에 반응한다.)
 *  */
public enum EnrollmentStatus {

    APPLIED("신청"),
    APPROVED("승인"),
    REJECTED("거부");

    private final String label;

    EnrollmentStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
