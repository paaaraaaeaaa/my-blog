package com.wanted.async.section03.retry;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /* time 보다 먼저 요청되었는데 아직 status 인 결제 */
    List<Payment> findByStatusAndRequestedAtBefore(Payment.Status status, LocalDateTime time);
}
