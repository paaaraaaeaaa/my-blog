package com.wanted.lms.payment.domain.repository;

import com.wanted.lms.payment.domain.model.Payment;

import java.util.Optional;

/* comment.
 *   [Port] 결제 저장소 계약. 구현(Adapter) : infrastructure.persistence.PaymentRepositoryAdapter
 *  */
public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findById(Long paymentId);

    Optional<Payment> findByEnrollmentId(Long enrollmentId);
}
