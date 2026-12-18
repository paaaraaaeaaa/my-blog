package com.wanted.async.section02.flow;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

/* comment.
 *   보드의 외부 시스템 "결제 시스템" (가짜) - 응답에 3초가 걸린다.
 *   PUT /payment-gateway/fail-mode?enabled=true 로 결제 거절을 흉내 낸다.
 *
 * comment.
 *   @Async + CompletableFuture
 *   - 호출하면 바로 CompletableFuture 를 돌려받고, 3초 뒤에 결과(승인 여부)가 채워진다.
 *  */
@Slf4j
@RestController
public class PaymentGateway {

    private boolean failMode;

    @PutMapping("/payment-gateway/fail-mode")
    public String failMode(@RequestParam boolean enabled) {
        this.failMode = enabled;
        return "결제 시스템 거절 모드 : " + enabled;
    }

    // TODO 2. 결제 시스템 호출(3초)을 다른 스레드에서 실행한다.
    @Async  // 비동기 외부 서비스 호출
    public CompletableFuture<Boolean> approve(Long paymentId, int amount) {
        log.info("[결제 시스템] 승인 요청 - paymentId={}, amount={} (3초 소요)", paymentId, amount);
        try {
            // 3초 간의 지연 의도적으로 발생
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("[결제 시스템] 승인 응답 - paymentId={}, 승인={}", paymentId, !failMode);
        return CompletableFuture.completedFuture(!failMode);
    }
}
