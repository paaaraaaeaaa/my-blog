package com.wanted.lms.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class ApiExceptionHandler {

    private final MeterRegistry meterRegistry;

    @ExceptionHandler
    public ProblemDetail handle(RuntimeException e, HandlerMethod handler) {
        HttpStatus status = switch (e) {
            case IllegalStateException rejected -> HttpStatus.CONFLICT;     // 정책이 막았다. (정원 확인)
            case NoSuchElementException notFound -> HttpStatus.NOT_FOUND;   // 없는 강좌, 수강, 결제
            default -> HttpStatus.INTERNAL_SERVER_ERROR;                    // 진짜 서버 오류 (예 : @Async 큐가 가득 찼다.)
        };
        String domain = StringUtils.unqualify(handler.getBeanType().getPackageName());
        meterRegistry.counter("lms.api.errors",
                "domain", domain, "status", String.valueOf(status.value()), "exception", e.getClass().getSimpleName()).increment();
        // [로그 설계 ③ 필터링] {level="ERROR"} 에는 "사람이 봐야 하는 것" 만 걸리게 한다.
        //   4xx (정원 초과 409, 없는 강좌 404) 는 정상적인 거절이다. ERROR 로 남기면 ERROR 필터와 알람 ③ 이 쓸모없어진다. (개수는 lms.api.errors 메트릭)
        //   스택 트레이스는 한 줄에 7KB 쯤 된다. 5xx 에만 붙인다. (ERROR 가 600줄 넘게 쌓이면 Loki 조회 한도 4MB 를 넘는다. loki-config.yaml)
        // TODO 6. 진짜 서버 오류(5xx)만 ERROR 와 스택 트레이스를 남긴다. 정상적인 거절(4xx)은 메트릭으로 충분하다.
        //         (log.atError().setCause(e) : event = "서버 오류", domain)
        if (status.is5xxServerError()) {
            log.atError().setCause(e).addKeyValue("event", "서버 오류").addKeyValue("domain", domain)
                    .log("[오류] {} - {}", domain, e.getMessage());
        }

        return ProblemDetail.forStatusAndDetail(status, e.getMessage());
    }
}
