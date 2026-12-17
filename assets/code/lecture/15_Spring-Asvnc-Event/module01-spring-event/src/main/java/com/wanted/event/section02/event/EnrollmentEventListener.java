package com.wanted.event.section02.event;

import com.wanted.event.common.enrollment.EnrollmentService;
import com.wanted.event.common.payment.PaymentCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/* comment.
 *   수강 관리 컨텍스트가 결제 컨텍스트의 이벤트를 구독한다.
 *   정책 : 결제 완료됨 -> (시스템) 수강 승인하기
 *
 *   @EventListener
 *   - 메서드의 파라미터 타입으로 받을 이벤트를 정한다.
 *   - 발행한 쪽과 같은 스레드, 같은 트랜잭션에서 "동기" 로 실행된다.
 *     -> 로그의 스레드 이름과 트랜잭션 이름을 확인한다.
 *     -> 리스너에서 예외가 나면 발행한 쪽(결제)까지 롤백된다.
 *   - @Order : 리스너가 여러 개일 때 실행 순서 (숫자가 작을수록 먼저)
 *  */
@Component
@RequiredArgsConstructor
public class EnrollmentEventListener {

    private final EnrollmentService enrollmentService;

    // TODO 2. PaymentCompletedEvent 를 구독한다. (실행 순서 1)
    @EventListener
    @Order(1)   // 이벤트 동작 순서 지정, 낮은 수를 가진 것이 가장 먼저 동작한다.
    public void approve(PaymentCompletedEvent event) {
        // TODO 3. 수강 승인하기
        enrollmentService.approve(event.enrollmentId());
    }
}
