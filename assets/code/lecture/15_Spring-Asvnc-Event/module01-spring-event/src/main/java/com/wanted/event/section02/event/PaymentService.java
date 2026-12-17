package com.wanted.event.section02.event;

import com.wanted.event.common.payment.Payment;
import com.wanted.event.common.payment.PaymentCompletedEvent;
import com.wanted.event.common.payment.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* comment.
 *   결제 컨텍스트는 자기 일(결제 저장)만 하고, "결제가 완료되었다" 는 사실을 이벤트로 발행한다.
 *   누가 이 이벤트를 받는지(수강, 알림 ...)는 모른다. -> 수강·알림에 대한 의존성이 사라졌다.
 *
 *   ApplicationEventPublisher.publishEvent(객체)
 *   - 스프링 컨테이너에 이벤트를 발행한다. 어떤 객체든 이벤트가 될 수 있다.
 *   - 컨테이너가 이벤트의 타입(PaymentCompletedEvent)을 받는 리스너를 찾아 호출한다.
 *  */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    // Section01 에서는 수강 서비스와 알림 서비스를 직접 의존했다.
    // Section02 에서는 의존을 폐기하고, 이벤트 발행기를 알려준다.
    // ApplicationEventPublisher : 이벤트 발행기
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Payment pay(Long enrollmentId, int amount) {
        Payment payment = paymentRepository.save(new Payment(enrollmentId, amount));
        log.info("[결제] 결제 완료됨 - paymentId={}", payment.getPaymentId());

        // TODO 1. 결제 완료됨을 다른 컨텍스트(수강, 알림)에 알린다. -> PaymentCompletedEvent 발행

        /* comment. 이벤트 발행 시 고려해야 할 점
        *   수강과 알람은 모두 결제가 완료되는 시점에 결제 관련 정보를 바탕으로 수강 DB 와 알림 DB 에 Insert 가 된다.
        *   따라서 이벤트 발행 시 해당 DB 가 필요한 값을 전달해주는 것이 중요하다.
        * */
        eventPublisher.publishEvent(
                // 결제 완료 이벤트 발행 시 결제 PK, 수강 PK, 수량 정보를 같이 전달한다. (이벤트 구독자들에게 전달할 정보들)
                new PaymentCompletedEvent(payment.getPaymentId(), payment.getEnrollmentId(), payment.getAmount())
        );

        log.info("[결제] 결제하기 메서드 끝 (아직 커밋 전)");
        return payment;
    }
}
