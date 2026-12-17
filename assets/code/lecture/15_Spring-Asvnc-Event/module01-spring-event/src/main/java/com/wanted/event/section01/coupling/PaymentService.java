package com.wanted.event.section01.coupling;

import com.wanted.event.common.enrollment.EnrollmentService;
import com.wanted.event.common.notification.NotificationSender;
import com.wanted.event.common.payment.Payment;
import com.wanted.event.common.payment.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/* comment.
 *   보드 : 결제하기 -> 결제 완료됨 -> (시스템) 수강 승인하기 -> 수강 승인됨
 *   결제, 수강, 알림은 서로 다른 바운디드 컨텍스트이다.
 *   보드의 컨텍스트 맵에서 결제 -> 수강 관리는 "Event" 로 연결하기로 했다.
 *   이번 섹션은 일부러 이벤트 없이, 결제가 다른 컨텍스트를 직접 호출하도록 만들었다.
 *
 *   [문제점]
 *   1. 결제 컨텍스트가 수강, 알림 컨텍스트를 모두 알고 있다.
 *      -> 결제 완료 후 할 일(포인트 적립, 강사 알림 ...)이 늘 때마다 결제 코드를 고쳐야 한다.
 *   2. 모든 작업이 하나의 트랜잭션으로 묶여 있다.
 *      -> 알림 시스템이 실패하면 결제와 수강 승인까지 모두 롤백된다. (PUT /notification/fail-mode 로 확인)
 *  */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    /* comment.
    *   Payment 도메인이 알람 도메인과 수강 도메인을 필드에 직접 의존하여
    *   도메인 간의 강한 결합이 발생하는 문제점이 발생한다.
    * */

    // 다른 컨텍스트에 대한 의존성
    private final EnrollmentService enrollmentService;
    private final NotificationSender notificationSender;

    @Transactional
    public Payment pay(Long enrollmentId, int amount) {
        Payment payment = paymentRepository.save(new Payment(enrollmentId, amount));
        log.info("[결제] 결제 완료됨 - paymentId={}", payment.getPaymentId());

        enrollmentService.approve(enrollmentId);                     // 수강 컨텍스트 직접 호출
        notificationSender.send(amount + "원 결제가 완료되었습니다.");   // 알림 컨텍스트 직접 호출
        return payment;
    }
}
