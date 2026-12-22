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

    // TODO 3. com.wanted.lms 아래 모든 *Service 클래스의 메서드를 감싼다. (@Around, within) -> lms.command{domain, command}
    // 해당 메서드는 Service 로 끝나는 클래스 내부 모든 메서드
    // 앞 뒤에 동작하는 AOP.
    @Around("within(com.wanted.lms..*Service)")
    public Object command(ProceedingJoinPoint joinPoint) throws Throwable {
        String domain = StringUtils.unqualify(joinPoint.getSignature().getDeclaringType().getPackageName());  // com.wanted.lms.payment -> payment
        return record(joinPoint, "lms.command", "domain", domain, "command", joinPoint.getSignature().getName());
    }

    // TODO 5. @ExternalSystem 을 붙인 메서드를 감싼다. (@Around, @annotation : 붙은 어노테이션은 externalSystem 파라미터로 받는다.)
    //         -> lms.external{system}
    @Around("@annotation(externalSystem)")
    public Object external(ProceedingJoinPoint joinPoint, ExternalSystem externalSystem) throws Throwable {
        return record(joinPoint, "lms.external", "system", externalSystem.value());
    }

    /* 걸린 시간을 Timer 에 남긴다. 예외가 나면 exception 태그에 예외 이름을 남긴다. */
    private Object record(ProceedingJoinPoint joinPoint, String name, String... tags) throws Throwable {
        // TODO 4. 걸린 시간을 Timer(name, tags)에 남긴다. 예외가 나면 exception 태그에 예외 이름(getSimpleName), 아니면 none
        //         (Timer.start -> proceed -> finally 에서 stop. 예외는 다시 던진다.)
        Timer.Sample sample = Timer.start(meterRegistry);
        String exception = "none";
        try {
            // AOP 타겟 메서드 실행
            return joinPoint.proceed();
        } catch (Throwable e) {
            exception = e.getClass().getSimpleName();
            throw e;
        } finally {
            // 타이메 메트릭 종료
            sample.stop(Timer.builder(name).tags(tags).tags("exception", exception).register(meterRegistry));
        }
    }
}
