package com.wanted.lms.payment;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
/* [module01] /actuator/health 에 결제 시스템 상태를 더한다. (빈 이름 paymentGatewayHealthIndicator -> 항목 이름 paymentGateway) */
// TODO 5. HealthIndicator 를 구현한다. (TODO 1 의 Actuator 가 있어야 한다.)
//         결제 시스템이 거절 모드(paymentGateway.isFailMode())면 DOWN + message "결제 시스템이 결제를 거절하고 있다.", 아니면 UP
@Component
@RequiredArgsConstructor
public class PaymentGatewayHealthIndicator implements HealthIndicator {
    // 외부 결제 시스템이라고 가정
    private final PaymentGateway paymentGateway;
    @Override
    public @Nullable Health health() {
        // isFailMode() : 결제 시스템 활성 여부를 true/false
        return paymentGateway.isFailMode()
                ? Health.down().withDetail("message", "외부 결제 시스템 거부").build()
                : Health.up().build();
    }
    /* comment. actuator 엔드포인트 중 health 엔드포인트 커스터마이징
     *   왜 커스텀 하는가?
     *   health 엔드포인트는 서버의 활성상태를 리턴하는 엔드포인트이다.
     *   우리가 개발하는 서버는 여러 외부 시스템들이 결합될 수 있기 때문에
     *   외부 시스템이 다운되면 해당 활성상태를 알려주기 위한 커스텀 작업이 필요하다.
     * */
}
