package com.wanted.event.section02.event;

import com.wanted.event.common.notification.NotificationSender;
import com.wanted.event.common.payment.PaymentCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/* comment.
 *   알림 컨텍스트도 같은 이벤트를 구독한다. (하나의 이벤트를 여러 컨텍스트가 받을 수 있다.)
 *   결제 코드는 바뀌지 않는다. 새로운 구독자를 추가하기만 하면 된다.
 *  */
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationSender notificationSender;

    // TODO 4. PaymentCompletedEvent 를 구독한다. (실행 순서 2)
    @EventListener
    @Order(2)
    public void notifyStudent(PaymentCompletedEvent event) {
        // TODO 5. 수강생에게 결제 완료 알림 보내기
        notificationSender.send(
                event.amount() + "원 결제가 정상 완료 되었습니다!"
        );
    }

    /* condition : SpEL 조건이 참일 때만 실행한다. (15만원 이상 결제는 관리자에게도 알린다.) */
    // TODO 6. 15만원 이상 결제일 때만 실행한다. (condition, 실행 순서 3)
    @EventListener(condition = "#event.amount() >= 1500000")
    @Order(3)
    public void notifyAdmin(PaymentCompletedEvent event) {
        // TODO 7. 관리자에게 고액 결제 알림 보내기
        notificationSender.send(
                "[관리자] 고액 결제 - 결제 ID : " + event.paymentId() + "특별 관리"
        );
    }
}
