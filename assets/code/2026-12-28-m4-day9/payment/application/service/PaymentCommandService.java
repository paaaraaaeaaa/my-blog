package com.wanted.lms.payment.application.service;

import com.wanted.lms.global.domain.DomainEvent;
import com.wanted.lms.global.domain.DomainRuleViolationException;
import com.wanted.lms.payment.application.command.PayCommand;
import com.wanted.lms.payment.application.port.EnrollmentPort;
import com.wanted.lms.payment.application.port.PayableEnrollment;
import com.wanted.lms.payment.application.port.PaymentGatewayPort;
import com.wanted.lms.payment.application.port.PaymentGatewayPort.PaymentResult;
import com.wanted.lms.payment.application.usecase.PaymentCommandUseCase;
import com.wanted.lms.payment.domain.model.Payment;
import com.wanted.lms.payment.domain.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.NoSuchElementException;

/* comment.
 *   [Application Service] 결제 컨텍스트의 흐름을 조립한다. 이 서비스가 아는 것은 모두 Port(인터페이스)다.
 *     EnrollmentPort     : 다른 컨텍스트(수강 관리)에게 묻는다.
 *     PaymentGatewayPort : 외부 시스템(결제 시스템)을 부른다.
 *     PaymentRepository  : 결제를 저장한다.
 *   수강 관리의 클래스, JPA, 결제 시스템의 HTTP 는 하나도 모른다. (ArchitectureTest 가 확인한다.)
 *
 *   이벤트 발행 순서 : 도메인이 기록 -> 서비스가 저장 -> 서비스가 발행 -> 커밋된 뒤 듣는 쪽이 반응 (@TransactionalEventListener)
 *  */
@Service
@Transactional
@RequiredArgsConstructor
public class PaymentCommandService implements PaymentCommandUseCase {

    private final EnrollmentPort enrollmentPort;
    private final PaymentGatewayPort paymentGatewayPort;
    private final PaymentRepository paymentRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Override
    public Long pay(PayCommand command) {
        PayableEnrollment enrollment = enrollmentPort.getPayableEnrollment(command.enrollmentId());
        if (!enrollment.payable()) {
            throw new DomainRuleViolationException("신청 상태의 수강만 결제할 수 있습니다.");
        }
        Payment payment = Payment.start(enrollment.enrollmentId(), enrollment.amount(), clock.instant());
        Long paymentId = paymentRepository.save(payment).getId();
        publish(payment.pullDomainEvents());  // 이벤트는 저장 전 객체(payment)가 들고 있다. 저장소는 새 객체를 돌려준다.
        return paymentId;
    }

    /* 결제 시작됨이 커밋된 뒤 다른 스레드에서 불린다. (PaymentStartedEventHandler)
       [수업용 단순화] 결제 시스템을 기다리는 2초 동안 트랜잭션(DB 연결)을 쥐고 있다. 결제가 몰리면 연결 풀이 바닥난다.
                       실서비스는 결제 시스템 호출을 트랜잭션 밖으로 빼고, 결과 저장만 트랜잭션으로 묶는다. */
    @Override
    public void finish(Long enrollmentId) {
        Payment payment = paymentRepository.findByEnrollmentId(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("결제가 없습니다. enrollmentId=" + enrollmentId));
        PaymentResult result = paymentGatewayPort.pay(payment.getId(), payment.getAmount());
        if (result.approved()) {
            payment.complete(clock.instant());
        } else {
            payment.fail(result.failureReason(), clock.instant());
        }
        paymentRepository.save(payment);
        publish(payment.pullDomainEvents());
    }

    /* Spring 의 이벤트 발행기로 넘긴다. 듣는 쪽(@TransactionalEventListener)은 이 트랜잭션이 커밋된 뒤에 받는다. */
    private void publish(List<DomainEvent> events) {
        events.forEach(eventPublisher::publishEvent);
    }
}
