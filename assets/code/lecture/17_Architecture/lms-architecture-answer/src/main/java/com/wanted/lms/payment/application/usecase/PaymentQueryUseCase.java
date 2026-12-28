package com.wanted.lms.payment.application.usecase;

/* [UseCase] 결제 결과 조회. 결제하기는 바로 답하고(202), 결과는 이 조회로 확인한다. */
public interface PaymentQueryUseCase {

    PaymentView findPayment(Long paymentId);
}
