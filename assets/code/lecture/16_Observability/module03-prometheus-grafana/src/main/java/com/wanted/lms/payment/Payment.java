package com.wanted.lms.payment;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_course_payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    public enum Status { REQUESTED, COMPLETED, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;
    private Long enrollmentId;
    private int amount;
    @Enumerated(EnumType.STRING)
    private Status status = Status.REQUESTED;
    private LocalDateTime requestedAt = LocalDateTime.now();

    /* 결제하기 -> 결제 시작됨 */
    public Payment(Long enrollmentId, int amount) {
        this.enrollmentId = enrollmentId;
        this.amount = amount;
    }

    /* 결제 시스템 응답 -> 결제 완료됨 / 결제 실패됨 */
    public void finish(boolean approved) {
        this.status = approved ? Status.COMPLETED : Status.FAILED;
    }
}
