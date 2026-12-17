package com.wanted.event.common.payment;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/* 결제 컨텍스트의 결제 */
@Entity
@Table(name = "tbl_course_payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    public enum Status { REQUESTED, COMPLETED, FAILED, REFUNDED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;
    private Long enrollmentId;
    private int amount;
    @Enumerated(EnumType.STRING)
    private Status status;
    private LocalDateTime requestedAt;

    /* 결제하기 -> 결제 완료됨 (이번 모듈에서는 결제 시스템 없이 바로 완료한다.) */
    public Payment(Long enrollmentId, int amount) {
        this.enrollmentId = enrollmentId;
        this.amount = amount;
        this.status = Status.COMPLETED;
        this.requestedAt = LocalDateTime.now();
    }
}
