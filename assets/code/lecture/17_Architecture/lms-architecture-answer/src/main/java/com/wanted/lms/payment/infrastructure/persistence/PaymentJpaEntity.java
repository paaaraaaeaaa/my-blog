package com.wanted.lms.payment.infrastructure.persistence;

import com.wanted.lms.payment.domain.model.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/* comment.
 *   [저장 모델] 테이블 arch_payment. enrollmentId 는 수강 관리의 ID 를 값으로만 가진다. (@ManyToOne 으로 잇지 않는다.)
 *   다른 컨텍스트의 엔티티와 JPA 연관 관계를 맺으면 두 컨텍스트가 한 덩어리가 된다.
 *  */
@Entity
@Table(name = "arch_payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class PaymentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long id;

    private Long enrollmentId;
    private int amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private String failureReason;
    private Instant startedAt;

    PaymentJpaEntity(Long enrollmentId, int amount, PaymentStatus status, Instant startedAt) {
        this.enrollmentId = enrollmentId;
        this.amount = amount;
        this.status = status;
        this.startedAt = startedAt;
    }

    void changeResult(PaymentStatus status, String failureReason) {
        this.status = status;
        this.failureReason = failureReason;
    }
}
