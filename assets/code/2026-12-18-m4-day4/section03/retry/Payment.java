package com.wanted.async.section03.retry;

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

    public enum Status { REQUESTED, COMPLETED, FAILED, REFUNDED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;
    private Long enrollmentId;
    private int amount;
    @Enumerated(EnumType.STRING)
    private Status status;
    private LocalDateTime requestedAt;

    /* 결제하기 -> 결제 시작됨 */
    public Payment(Long enrollmentId, int amount) {
        this.enrollmentId = enrollmentId;
        this.amount = amount;
        this.status = Status.REQUESTED;
        this.requestedAt = LocalDateTime.now();
    }

    /* 결제 시스템 응답 -> 결제 완료됨 / 결제 실패됨
     * 재시도와 스케줄러가 같은 결제를 두 번 반영해도 결과가 바뀌지 않도록 REQUESTED 일 때만 바꾼다. (멱등) */
    public void finish(boolean approved) {
        if (status != Status.REQUESTED) {
            return;
        }
        this.status = approved ? Status.COMPLETED : Status.FAILED;
    }
}
