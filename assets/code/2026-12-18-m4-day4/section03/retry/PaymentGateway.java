package com.wanted.async.section03.retry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/* comment.
 *   보드의 외부 시스템 "결제 시스템" (가짜) - 응답에 1초가 걸린다.
 *   - PUT /payment-gateway/timeout?count=2    : 다음 2번의 호출은 응답 시간 초과
 *   - PUT /payment-gateway/reject?enabled=true : 결제 거절 (카드 한도 초과 같은 업무상 거절)
 *
 *   [ 재시도할 실패 vs 재시도하지 않을 실패 ]
 *   - 응답 시간 초과, 연결 끊김 같은 "일시적 장애" : 잠시 뒤에 다시 하면 성공할 수 있다. -> 재시도 O
 *   - 결제 거절(한도 초과) 같은 "업무상 거절"      : 몇 번을 다시 해도 결과가 같다.     -> 재시도 X
 *
 *   [ 멱등성 ] 같은 요청을 여러 번 보내도 결과가 한 번 보낸 것과 같아야 한다.
 *   - 응답 시간 초과는 "실패" 가 아니라 "결과를 모름" 이다. 결제 시스템은 이미 승인했을 수도 있다.
 *   - 그래서 재시도하면 두 번 결제될 위험이 있다. -> paymentId 를 멱등 키로 보내고,
 *     결제 시스템은 이미 처리한 paymentId 면 다시 결제하지 않고 처음 결과를 돌려준다. (실제 PG 사도 이렇게 한다.)
 *  */
@Slf4j
@RestController
public class PaymentGateway {

    /* 결제 시스템에 남은 처리 결과 (paymentId -> 승인 여부) */
    private final Map<Long, Boolean> results = new ConcurrentHashMap<>();
    private final AtomicInteger timeoutCount = new AtomicInteger();
    private boolean rejectMode;

    @PutMapping("/payment-gateway/timeout")
    public String timeout(@RequestParam int count) {
        timeoutCount.set(count);
        return "다음 " + count + "번의 호출은 응답 시간 초과";
    }

    @PutMapping("/payment-gateway/reject")
    public String reject(@RequestParam boolean enabled) {
        this.rejectMode = enabled;
        return "결제 시스템 거절 모드 : " + enabled;
    }

    /* comment.
     *   @Retryable : 메서드가 예외를 던지면 다시 호출한다.
     *   - includes   : 이 예외일 때만 재시도한다. 다른 예외는 바로 실패한다.
     *   - maxRetries : 최대 재시도 횟수. 첫 호출은 세지 않는다. (3 이면 최대 4번 호출)
     *   - delay, multiplier : 재시도 간격을 0.5초 -> 1초 -> 2초 로 늘린다. (지수 백오프)
     *                         장애가 난 시스템에 요청을 쏟아부어 더 힘들게 만들지 않기 위해서이다.
     *   (jitter 를 주면 간격을 조금씩 흩뜨려서, 여러 요청이 같은 순간에 몰려 재시도하는 것도 막을 수 있다.)
     *
     *   @Async 와 함께 쓰면 재시도도 비동기 스레드 안에서 일어난다.
     *   -> 사용자는 이미 202 응답을 받았다. 대신 재시도하는 동안 async 스레드 하나를 계속 붙잡고 있다.
     *  */
    @Async
    // TODO 2. 응답 시간 초과(GatewayTimeoutException)일 때만 최대 3번 재시도한다. 간격은 0.5초에서 시작해 2배씩 늘린다.
    // @Retrayable 어노테이션은 해당 approve 메서드가 예외를 던지면
    // 다시 시도할 수 있게 해주는 어노테이션이다.
    // GatewayTimmeException : 외부 시스템 응답지연 에러
    // includes = GatewayTimeoutException.class , maxRetries = 3 , delay = 500 , multiplier = 2
    // GatewayTimeoutException 에러가 발생하면 최대 3번 재시도, 3번 재시도를 할 때 0.5 초 뒤에 재시도를 할 것이며
    // 1회 재시도 후 2배 지연 간격으로 시도할 것이다
    @Retryable(includes = GatewayTimeoutException.class, maxRetries = 3, delay = 500, multiplier = 2)
    public CompletableFuture<Boolean> approve(Long paymentId, int amount) {
        log.info("[결제 시스템] 승인 요청 - paymentId={}", paymentId);
        sleep(1000);

        // 같은 paymentId 는 한 번만 처리한다. (두 번째 요청부터는 처음 결과를 그대로 돌려준다.)
        boolean approved = results.computeIfAbsent(paymentId, id -> {
            log.info("[결제 시스템] 결제 처리 (paymentId 당 한 번만 실행된다.) - paymentId={}, 승인={}", id, !rejectMode);
            return !rejectMode;
        });

        if (timeoutCount.getAndUpdate(n -> Math.max(0, n - 1)) > 0) {
            log.warn("[결제 시스템] 응답 시간 초과 - paymentId={}", paymentId);
            throw new GatewayTimeoutException(paymentId);
        }
        return CompletableFuture.completedFuture(approved);
    }

    /* 결제 결과 조회 - 기록이 없으면 null (요청이 결제 시스템에 도착하지 않았다.) */
    public Boolean findResult(Long paymentId) {
        return results.get(paymentId);
    }

    public static class GatewayTimeoutException extends RuntimeException {
        public GatewayTimeoutException(Long paymentId) {
            super("결제 시스템 응답 시간 초과 - paymentId=" + paymentId);
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
