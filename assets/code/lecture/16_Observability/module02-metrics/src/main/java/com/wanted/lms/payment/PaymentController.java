package com.wanted.lms.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentGateway paymentGateway;
    private final PaymentRepository paymentRepository;

    /* 결제하기 : 결제 시작됨을 저장(커밋)하고, 결제 시스템은 다른 스레드에서 부른다. 기다리지 않고 바로 202 로 응답한다. */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Payment pay(@RequestParam Long enrollmentId) {
        Payment payment = paymentService.start(enrollmentId);
        paymentGateway.approve(payment.getPaymentId(), payment.getAmount())
                .thenAccept(approved -> paymentService.finish(payment.getPaymentId(), approved));
        return payment;
    }

    /* 결제 결과 조회 (수강생이 결과 화면을 새로 고친다.) */
    @GetMapping("/{paymentId}")
    public Payment payment(@PathVariable Long paymentId) {
        return paymentRepository.findById(paymentId).orElseThrow();
    }
}
