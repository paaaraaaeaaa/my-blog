package com.wanted.async.section02.flow;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    /* 결제하기 -> 결제 시작됨 (결제 INSERT, REQUESTED) */
    @Transactional
    public Payment start(Long enrollmentId, int amount) {
        Payment payment = paymentRepository.save(new Payment(enrollmentId, amount));
        log.info("[결제] 결제 시작됨 - paymentId={}", payment.getPaymentId());
        return payment;
    }

    /* 결제 시스템 응답 -> 결제 완료됨 / 결제 실패됨 (결제 UPDATE) */
    @Transactional
    public void finish(Long paymentId, boolean approved) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow();
        payment.finish(approved);
        log.info("[결제] {} - paymentId={}", approved ? "결제 완료됨" : "결제 실패됨", paymentId);
    }

    @Transactional(readOnly = true)
    public Payment findPayment(Long paymentId) {
        return paymentRepository.findById(paymentId).orElseThrow();
    }
}
