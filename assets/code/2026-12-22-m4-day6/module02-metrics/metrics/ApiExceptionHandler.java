package com.wanted.lms.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;

import java.util.NoSuchElementException;

/* comment.
 *   [module02] RestControllerAdvice : 예외를 알맞은 상태 코드로 바꾸고, 오류를 도메인별로 센다. -> lms.api.errors{domain, status, exception}
 *   정원이 가득 찬 것은 정상적인 거절(409)이다. 500 으로 응답하면 서버 오류율에 섞여서 진짜 장애를 가린다.
 *   서버 오류율 = 5xx 오류 수 ÷ 전체 요청 수(lms.api)
 *  */
@RestControllerAdvice
@RequiredArgsConstructor
public class ApiExceptionHandler {

    private final MeterRegistry meterRegistry;

    @ExceptionHandler
    public ProblemDetail handle(RuntimeException e, HandlerMethod handler) {
        // TODO 8. [같이 작성] 예외 -> 409 / 404 / 500 - 아래 switch 전체
        HttpStatus status = switch (e) {
            case IllegalStateException rejected -> HttpStatus.CONFLICT;     // 정책이 막았다. (정원 확인)
            case NoSuchElementException notFound -> HttpStatus.NOT_FOUND;   // 없는 강좌, 수강, 결제
            default -> HttpStatus.INTERNAL_SERVER_ERROR;                    // 진짜 서버 오류 (예 : @Async 큐가 가득 찼다.)
        };
        String domain = StringUtils.unqualify(handler.getBeanType().getPackageName());
        // TODO 9. [같이 작성] 오류 Counter - 아래 meterRegistry.counter 2줄
        meterRegistry.counter("lms.api.errors",
                "domain", domain, "status", String.valueOf(status.value()), "exception", e.getClass().getSimpleName()).increment();
        return ProblemDetail.forStatusAndDetail(status, e.getMessage());
    }
}
