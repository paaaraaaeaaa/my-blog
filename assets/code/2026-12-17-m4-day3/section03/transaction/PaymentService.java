package com.wanted.event.section03.transaction;

import com.wanted.event.common.payment.Payment;
import com.wanted.event.common.payment.PaymentCompletedEvent;
import com.wanted.event.common.payment.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* section02 와 같은 코드이다. 바뀐 것은 리스너(@TransactionalEventListener)뿐이다. */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Payment pay(Long enrollmentId, int amount) {
        Payment payment = paymentRepository.save(new Payment(enrollmentId, amount));
        log.info("[결제] 결제 완료됨 - paymentId={}", payment.getPaymentId());

        // TODO 1. 결제 완료됨을 다른 컨텍스트(수강, 알림)에 알린다. -> PaymentCompletedEvent 발행
        eventPublisher.publishEvent(
                // 결제 완료 이벤트 발행 시 결제 PK, 수강 PK, 수량 정보를 같이 전달한다. (이벤트 구독자들에게 전달할 정보들)
                new PaymentCompletedEvent(payment.getPaymentId(), payment.getEnrollmentId(), payment.getAmount())
        );

        log.info("[결제] 결제하기 메서드 끝 (아직 커밋 전)");
        return payment;
    }
}
