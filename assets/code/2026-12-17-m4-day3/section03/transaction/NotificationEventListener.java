package com.wanted.event.section03.transaction;

import com.wanted.event.common.notification.NotificationSender;
import com.wanted.event.common.payment.PaymentCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/* comment.
 *   결제가 커밋된 뒤에 알림을 보낸다.
 *   - 알림이 실패해도 결제와 수강 승인은 이미 커밋되었으므로 롤백되지 않는다.
 *   - AFTER_COMMIT 리스너의 예외는 호출한 쪽에 전달되지 않고 로그로만 남는다.
 *  */
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationSender notificationSender;

    // TODO 4. 결제가 커밋된 뒤에 실행한다.
    @TransactionalEventListener
    public void notifyStudent(PaymentCompletedEvent event) {
        // TODO 5. 수강생에게 결제 완료 알림 보내기
        notificationSender.send(event.amount() + "원 결제 완료!");
    }
}
