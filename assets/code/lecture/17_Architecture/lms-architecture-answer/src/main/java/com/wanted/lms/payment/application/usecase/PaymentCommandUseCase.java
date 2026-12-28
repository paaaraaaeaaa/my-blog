package com.wanted.lms.payment.application.usecase;

import com.wanted.lms.payment.application.command.PayCommand;

/* comment.
 *   [UseCase] 결제 컨텍스트가 밖에 여는 문.
 *  */
public interface PaymentCommandUseCase {

    /* [보드] 수강생 : 결제하기 -> 결제 시작됨. 결제 id 를 바로 돌려준다. 결과는 나중에 나온다. (GET /payments/{id}) */
    Long pay(PayCommand command);

    /* [보드] 결제 시스템 -> 결제 완료됨 / 결제 실패됨. 부르는 곳 : 결제 시작됨을 듣는 PaymentStartedEventHandler */
    void finish(Long enrollmentId);
}
