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
        request.setAttribute(SAMPLE, Timer.start(meterRegistry));
        return true;
    }

    /* 응답이 끝난 뒤 : ControllerAdvice 가 정한 상태 코드(409, 500 ...)까지 보고 남긴다. */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod method)) {
            return;
        }
        Timer timer = Timer.builder("lms.api")
                .tag("domain", StringUtils.unqualify(method.getBeanType().getPackageName()))
                .tag("api", request.getMethod() + " " + request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE))  // /payments/{paymentId}
                .tag("status", String.valueOf(response.getStatus()))
                .register(meterRegistry);
        ((Timer.Sample) request.getAttribute(SAMPLE)).stop(timer);
    }
}
