package com.wanted.async.section03.retry;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentGateway paymentGateway;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Payment pay(@RequestParam Long enrollmentId, @RequestParam int amount) {
        Payment payment = paymentService.start(enrollmentId, amount);
        Long paymentId = payment.getPaymentId();

        /* 재시도 정책이 적용될 때 비동기 메서드 */
        paymentGateway.approve(paymentId, payment.getAmount())                 // 재시도는 이 안에서 일어난다.
                .thenAccept(approved -> paymentService.finish(paymentId, approved))
                .exceptionally(e -> {
                    // 재시도를 다 써도 응답이 없다 = 결과를 모른다. 실패로 단정하지 않고 REQUESTED 로 남긴다.
                    log.warn("[결제] 재시도 모두 실패 ({}) -> REQUESTED 로 두고 스케줄러가 다시 확인한다.", e.getCause().getMessage());
                    return null;
                });

        return payment;
    }

    @GetMapping("/{paymentId}")
    public Payment payment(@PathVariable Long paymentId) {
        return paymentService.findPayment(paymentId);
    }
}
