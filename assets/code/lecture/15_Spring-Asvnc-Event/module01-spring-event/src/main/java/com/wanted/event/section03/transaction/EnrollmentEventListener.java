package com.wanted.event.section03.transaction;

import com.wanted.event.common.enrollment.EnrollmentService;
import com.wanted.event.common.payment.PaymentCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/* comment.
 *   @TransactionalEventListener
 *   - 이벤트를 발행한 트랜잭션의 "결과" 에 맞춰 리스너를 실행한다.
 *   - phase 속성으로 실행 시점을 고른다.
 *       AFTER_COMMIT (기본값) : 커밋에 성공한 뒤 실행 -> "결제가 확정된 뒤에" 수강을 승인한다.
 *       AFTER_ROLLBACK        : 롤백된 뒤 실행
 *       AFTER_COMPLETION      : 커밋이든 롤백이든 끝난 뒤 실행
 *       BEFORE_COMMIT         : 커밋 직전, 같은 트랜잭션 안에서 실행
 *   - 트랜잭션이 없는 곳에서 발행된 이벤트는 기본적으로 무시된다. (fallbackExecution = true 로 바꿀 수 있다.)
 *
 *  comment.
 *   [주의] AFTER_COMMIT 리스너에서 DB 를 변경할 때
 *   - 커밋은 끝났지만 원래 트랜잭션의 자원(커넥션, 영속성 컨텍스트)은 아직 정리되지 않고 묶여 있다.
 *   - 이때 @Transactional(REQUIRED) 메서드를 호출하면 그 자원을 그대로 이어서 쓰게 되고,
 *     변경 내용이 DB 에 반영되지 않는다. (예외도 나지 않고 조용히 사라진다.)
 *   - 그래서 리스너에 REQUIRES_NEW 를 붙여 완전히 새로운 트랜잭션에서 수강을 승인한다.
 *   - 참고 : 스프링 6.1 부터는 @TransactionalEventListener 에 @Transactional 을 붙일 때
 *           REQUIRES_NEW 또는 NOT_SUPPORTED 만 허용한다. (REQUIRED 를 붙이면 실행 시 오류)
 *  */
@Component
@RequiredArgsConstructor
public class EnrollmentEventListener {

    private final EnrollmentService enrollmentService;

    // TODO 2. 결제가 커밋된 뒤에 실행한다. (먼저 @TransactionalEventListener 만 붙여서 결과를 확인해 보자.)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    // REQUIRES_NEW 는 기존 트랜젝션 범위에서 벗어나 새로운 트랜젝션에서 진행하게 하는 설정이다.
    public void approve(PaymentCompletedEvent event) {
        // TODO 3. 수강 승인하기
        enrollmentService.approve(event.enrollmentId());
    }
}
