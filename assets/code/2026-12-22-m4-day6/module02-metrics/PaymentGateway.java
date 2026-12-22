package com.wanted.lms.payment;

import com.wanted.lms.metrics.ExternalSystem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

/* 보드의 외부 시스템 "결제 시스템" (가짜) : 승인에 3초가 걸린다. fail-mode 를 켜면 결제를 거절한다. */
@Slf4j
@RestController
public class PaymentGateway {

    private boolean failMode;

    @PutMapping("/payment-gateway/fail-mode")
    public String failMode(@RequestParam boolean enabled) {
        this.failMode = enabled;
        return "결제 시스템 거절 모드 : " + enabled;
    }

    /* [module01] 결제 시스템 HealthIndicator 가 읽는다. */
    public boolean isFailMode() {
        return failMode;
    }

    @Async
    // TODO 6. 외부 시스템(결제 시스템)을 부르는 메서드다. 호출 시간을 잰다. (@ExternalSystem, 이름 payment-gateway)
    // 직접 커스텀한 어노테이션
    @ExternalSystem("payment-gateway")
    public CompletableFuture<Boolean> approve(Long paymentId, int amount) {
        boolean approved = !failMode;  // 요청을 받은 순간 승인 여부가 정해진다. (3초 안에 거절 모드를 꺼도 이 결제는 거절된다.)
        log.info("[결제 시스템] 승인 요청 - paymentId={}, amount={} (3초 소요)", paymentId, amount);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.debug("[결제 시스템] 승인 응답 - paymentId={}, approved={}", paymentId, approved);  // [module01] loggers 로 DEBUG 를 켜면 보인다.
        return CompletableFuture.completedFuture(approved);
    }
}
