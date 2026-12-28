package com.wanted.lms.payment.presentation;

import com.wanted.lms.payment.application.usecase.PaymentCommandUseCase;
import com.wanted.lms.payment.application.usecase.PaymentQueryUseCase;
import com.wanted.lms.payment.application.usecase.PaymentView;
import com.wanted.lms.payment.presentation.request.PayRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/* [Adapter (들어오는 쪽)] 결제 컨텍스트의 HTTP 입구 */
@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentCommandUseCase paymentCommandUseCase;
    private final PaymentQueryUseCase paymentQueryUseCase;

    /* [CUD 2] 결제하기 -> 202 Accepted { paymentId }
       202 : "요청은 받았다. 결과는 아직이다." 결과는 결제 시스템이 답한 뒤 아래 조회로 확인한다. */
    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PayResponse pay(@Valid @RequestBody PayRequest request) {
        return new PayResponse(paymentCommandUseCase.pay(request.toCommand()));
    }

    /* [조회 3] 결제 결과 (화면은 결제 중일 때 1초마다 다시 묻는다.) */
    @GetMapping("/payments/{paymentId}")
    public PaymentView payment(@PathVariable Long paymentId) {
        return paymentQueryUseCase.findPayment(paymentId);
    }

    public record PayResponse(Long paymentId) {
    }
}
