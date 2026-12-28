package com.wanted.lms.payment.infrastructure.persistence;

import com.wanted.lms.payment.domain.model.Payment;
import com.wanted.lms.payment.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/* [Adapter] 결제 저장소 Port 의 JPA 구현. (1일차의 EnrollmentRepositoryAdapter 와 같은 모양이다.) */
@Repository
@RequiredArgsConstructor
class PaymentRepositoryAdapter implements PaymentRepository {

    private final SpringDataPaymentRepository repository;

    @Override
    public Payment save(Payment payment) {
        PaymentJpaEntity entity = payment.getId() == null
                ? new PaymentJpaEntity(payment.getEnrollmentId(), payment.getAmount(), payment.getStatus(), payment.getStartedAt())
                : repository.findById(payment.getId()).orElseThrow();
        entity.changeResult(payment.getStatus(), payment.getFailureReason());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Payment> findById(Long paymentId) {
        return repository.findById(paymentId).map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByEnrollmentId(Long enrollmentId) {
        return repository.findByEnrollmentId(enrollmentId).map(this::toDomain);
    }

    private Payment toDomain(PaymentJpaEntity entity) {
        return Payment.restore(entity.getId(), entity.getEnrollmentId(), entity.getAmount(),
                entity.getStatus(), entity.getFailureReason(), entity.getStartedAt());
    }
}
