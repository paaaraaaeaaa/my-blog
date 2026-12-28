package com.wanted.lms.payment.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/* Spring Data JPA. 어댑터 안에서만 쓴다. (package-private) */
interface SpringDataPaymentRepository extends JpaRepository<PaymentJpaEntity, Long> {

    Optional<PaymentJpaEntity> findByEnrollmentId(Long enrollmentId);
}
