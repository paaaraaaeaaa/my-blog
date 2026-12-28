package com.wanted.lms.payment.infrastructure.gateway;

import com.wanted.lms.payment.application.port.PaymentGatewayPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/* comment.
 *   [Adapter (나가는 쪽)] 외부 결제 시스템(PG)을 흉내 낸다. 수업에는 진짜 PG 가 없다.
 *     2초 걸린다. (진짜 PG 도 몇 초 걸린다.)
 *     100만 원이 넘으면 '한도 초과' 로 거절한다. -> AI 엔지니어 부트캠프(150만 원)로 결제 실패됨을 본다.
 *   진짜 PG 로 바꿀 때는 이 클래스 대신 PG 사의 API 를 부르는 어댑터를 만든다. PaymentGatewayPort 와 서비스는 그대로다.
 *  */
@Slf4j
@Component
public class FakePaymentGatewayAdapter implements PaymentGatewayPort {

    private static final int LIMIT = 1_000_000;

    @Override
    public PaymentResult pay(Long paymentId, int amount) {
        log.info("[결제 시스템] 결제 요청 - paymentId={}, amount={} (2초 걸린다)", paymentId, amount);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return PaymentResult.reject("결제 시스템 응답 없음");
        }
        if (amount > LIMIT) {
            log.info("[결제 시스템] 거절 - paymentId={} (한도 초과)", paymentId);
            return PaymentResult.reject("한도 초과 (100만 원)");
        }
        log.info("[결제 시스템] 승인 - paymentId={}", paymentId);
        return PaymentResult.approve();
    }
}
