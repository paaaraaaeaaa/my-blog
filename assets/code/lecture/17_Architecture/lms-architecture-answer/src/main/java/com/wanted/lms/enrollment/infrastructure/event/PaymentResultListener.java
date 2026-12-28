package com.wanted.lms.enrollment.infrastructure.event;

import com.wanted.lms.enrollment.application.usecase.EnrollmentCommandUseCase;
import com.wanted.lms.payment.domain.event.PaymentCompletedEvent;
import com.wanted.lms.payment.domain.event.PaymentFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/* comment.
 *   [Adapter (들어오는 쪽)] [보드 8단계] 결제 -> 수강 관리 (Event)
 *   결제 컨텍스트가 발행한 이벤트를 듣고, 수강 관리의 말(커맨드)로 바꿔 UseCase 를 부른다.
 *     결제 완료됨 -> 수강 승인하기,  결제 실패됨 -> 수강 거부하기   (보드 5단계 : 액터 '시스템' 이 실행하는 커맨드)
 *   Controller 가 HTTP 요청을 UseCase 호출로 바꾸듯, 이 리스너는 이벤트를 UseCase 호출로 바꾼다. 그래서 infrastructure 에 있다.
 *   수강 관리가 아는 결제의 것은 이벤트(결제가 공개한 약속) 뿐이다. 결제의 Payment, 저장소, 결제 시스템은 모른다.
 *
 *   @TransactionalEventListener(AFTER_COMMIT) : 결제 결과가 DB 에 커밋된 뒤에만 반응한다. (롤백된 결제에 반응하지 않는다.)
 *   @Async : 다른 스레드의 새 트랜잭션에서 수강을 바꾼다. 수강 쪽이 실패해도 이미 끝난 결제는 그대로다.
 *  */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentResultListener {

    private final EnrollmentCommandUseCase enrollmentCommandUseCase;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(PaymentCompletedEvent event) {
        log.info("[수강] 결제 완료됨을 받았다 -> 수강 승인하기 (enrollmentId={})", event.enrollmentId());
        enrollmentCommandUseCase.approve(event.enrollmentId());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(PaymentFailedEvent event) {
        log.info("[수강] 결제 실패됨을 받았다 -> 수강 거부하기 (enrollmentId={}, 사유={})", event.enrollmentId(), event.reason());
        enrollmentCommandUseCase.reject(event.enrollmentId());
    }
}
