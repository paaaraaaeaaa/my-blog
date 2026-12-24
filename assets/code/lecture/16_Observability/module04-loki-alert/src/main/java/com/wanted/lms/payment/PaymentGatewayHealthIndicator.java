package com.wanted.lms.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/* [module01] /actuator/health 에 결제 시스템 상태를 더한다. (빈 이름 paymentGatewayHealthIndicator -> 항목 이름 paymentGateway) */
@Component
@RequiredArgsConstructor
public class PaymentGatewayHealthIndicator implements HealthIndicator {

    private final PaymentGateway paymentGateway;

    @Override
    public Health health() {
        return paymentGateway.isFailMode()
                ? Health.down().withDetail("message", "결제 시스템이 결제를 거절하고 있다.").build()
                : Health.up().build();
    }
}
