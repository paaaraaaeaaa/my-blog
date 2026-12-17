package com.wanted.event.section03.transaction;

import com.wanted.event.common.payment.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/payments")
    public Payment pay(@RequestParam Long enrollmentId, @RequestParam int amount) {
        return paymentService.pay(enrollmentId, amount);
    }
}
