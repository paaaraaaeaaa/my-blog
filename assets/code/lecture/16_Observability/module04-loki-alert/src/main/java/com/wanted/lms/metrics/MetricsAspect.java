package com.wanted.lms.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/* comment.
 *   [module02] AOP : 메서드를 고치지 않고 메서드 앞뒤에서 시간을 잰다.
 *   1. 도메인별   : 서비스(*Service)의 메서드 = 보드의 Command (수강 신청하기, 결제하기 ...)  -> lms.command{domain, command, exception}
 *   2. 특징별     : @ExternalSystem 을 붙인 메서드 = 외부 시스템 호출                     -> lms.external{system, exception}
 *   웹 요청이 아닌 곳(다른 스레드에서 도는 결제 완료 처리)도 잴 수 있다. interceptor 는 웹 요청만 본다.
 *  */
@Aspect
@Component
@RequiredArgsConstructor
public class MetricsAspect {

    private final MeterRegistry meterRegistry;

    @Around("within(com.wanted.lms..*Service)")
    public Object command(ProceedingJoinPoint joinPoint) throws Throwable {
        String domain = StringUtils.unqualify(joinPoint.getSignature().getDeclaringType().getPackageName());  // com.wanted.lms.payment -> payment
        return record(joinPoint, "lms.command", "domain", domain, "command", joinPoint.getSignature().getName());
    }

    @Around("@annotation(externalSystem)")
    public Object external(ProceedingJoinPoint joinPoint, ExternalSystem externalSystem) throws Throwable {
        return record(joinPoint, "lms.external", "system", externalSystem.value());
    }

    /* 걸린 시간을 Timer 에 남긴다. 예외가 나면 exception 태그에 예외 이름을 남긴다. */
    private Object record(ProceedingJoinPoint joinPoint, String name, String... tags) throws Throwable {
        Timer.Sample sample = Timer.start(meterRegistry);
        String exception = "none";
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            exception = e.getClass().getSimpleName();
            throw e;
        } finally {
            sample.stop(Timer.builder(name).tags(tags).tag("exception", exception).register(meterRegistry));
        }
    }
}
