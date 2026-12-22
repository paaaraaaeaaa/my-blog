package com.wanted.lms.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/* comment.
 *   [module02] Interceptor : 모든 API 요청의 수와 시간을 도메인별로 잰다. -> lms.api{domain, api, status}
 *   기본 메트릭 http.server.requests 에는 도메인이 없다. 컨트롤러의 패키지(course, enrollment, payment)를 domain 태그로 붙인다.
 *   (WebMvcConfigurer 도 함께 구현해서 자기 자신을 interceptor 로 등록한다.)
 *
 * comment.
 *  단순 시스템에서 제공해주는 metric 들만 보는 것이 아닌, 우리가 필요로 하는 핵심 비즈니스 metric 을 직접 커스텀하여 등록할 수 있다.
 *  */
@Component
@RequiredArgsConstructor
public class ApiMetricsInterceptor implements HandlerInterceptor, WebMvcConfigurer {

    private static final String SAMPLE = "lms.api.sample";
    private final MeterRegistry meterRegistry;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this).excludePathPatterns("/error");
    }

    /* 컨트롤러 실행 전 : 시간 재기 시작 */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // TODO 1. 시간 재기를 시작하고 요청에 보관한다. (Timer.start, request.setAttribute(SAMPLE, ...))
        request.setAttribute(SAMPLE, Timer.start(meterRegistry));
        return true;
    }

    /* 응답이 끝난 뒤 : ControllerAdvice 가 정한 상태 코드(409, 500 ...)까지 보고 남긴다. */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod method)) {
            return;
        }
        // TODO 2. lms.api Timer 에 걸린 시간을 남긴다. (보관해 둔 Timer.Sample 을 stop)
        //         태그 : domain (컨트롤러 패키지 이름), api (HTTP 메서드 + 경로 패턴 /payments/{paymentId}), status (응답 코드)
        Timer timer = Timer.builder("lms.api")
                .tag("domain", StringUtils.unqualify(method.getBeanType().getPackageName()))
                .tag("api", request.getMethod() + " " + request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE))  // /payments/{paymentId}
                .tag("status", String.valueOf(response.getStatus()))
                .register(meterRegistry);
        ((Timer.Sample) request.getAttribute(SAMPLE)).stop(timer);
    }
}
