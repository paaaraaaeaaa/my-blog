package com.wanted.lms.log;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Map;
import java.util.UUID;

/* comment.
 *   [module04] 요청마다 식별자 두 개를 모든 로그에 붙인다. -> 로그 JSON 의 "requestId", "userId" 필드 (MDC)
 *     requestId : 요청 하나. 서버가 요청마다 새로 만든다. (UUID) -> 장애 조사, CS 문의 ("이 요청에서 무슨 일이?")
 *     userId    : 사람 한 명 (가명 ID). 인증이 정한다. 프론트가 보내는 값이 아니다. -> 행동 로그, 개인화 ("이 사람은 무엇을?")
 *   requestId 로는 개인화를 할 수 없다. 요청마다 바뀌어서 어제 본 강좌와 오늘 신청한 강좌를 잇지 못한다. 그래서 둘 다 둔다.
 *   이름 같은 개인정보는 넣지 않는다. 가명 ID 만으로도 "같은 사람이 한 행동" 을 이어 볼 수 있다. (docs/behavior-log.md)
 *  */
@Component
public class UserContextInterceptor implements HandlerInterceptor, WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // [로그 설계 ② key] MDC 에 넣은 key 는 이 요청의 모든 로그에 저절로 붙는다. (코드마다 addKeyValue 를 반복하지 않는다.)
        //   requestId : 한 요청을 끝까지 따라가는 key. {app="lms"} | json | requestId="..." 로 그 요청의 로그만 모은다.
        //   userId    : 가명 ID 만 넣는다. 이름 · 이메일 · 전화번호는 key 로도 값으로도 넣지 않는다. (로그는 여러 사람이 보고, 지우기 어렵다.)
        // TODO 7. MDC 에 식별자 두 개를 넣는다.
        //         requestId : 요청마다 새 UUID (UUID.randomUUID). 응답 헤더 X-Request-Id 에도 넣는다.
        //         userId    : currentUserId(request) - 누구인지는 인증이 정한다. (아래 메서드)
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        response.setHeader("X-Request-Id", requestId);  // 프론트는 받기만 한다. 오류 화면에 보여 주면 CS 문의 때 이 값으로 로그를 찾는다.
        MDC.put("userId", currentUserId(request));
        return true;
    }

    /* 누구인지는 인증이 정한다. 클라이언트가 보낸 userId 를 그대로 믿으면 누구나 남의 ID 로 기록할 수 있다.
       실제 서비스 : Spring Security 가 토큰을 검증한 뒤의 인증 정보에서 꺼낸다. (인터셉터는 Security 필터 뒤에 돌아서 바로 쓸 수 있다.)
           Authentication auth = SecurityContextHolder.getContext().getAuthentication();
           return auth == null || auth instanceof AnonymousAuthenticationToken ? "anonymous" : auth.getName();  // JWT 라면 sub = 가명 ID
       수업 : 로그인 기능이 없어서 X-User-Id 헤더로 흉내 낸다. */
    private String currentUserId(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        return userId != null ? userId : "anonymous";
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // [로그 설계 ② key] 빼지 않으면 이 스레드가 다음에 하는 일의 로그에 앞 요청의 requestId, userId 가 남는다. (남의 행동으로 기록된다.)
        // TODO 8. 요청이 끝나면 MDC 에서 requestId, userId 를 뺀다. (요청 스레드는 다음 요청에 다시 쓰인다.)
        MDC.remove("requestId");
        MDC.remove("userId");

    }

    /* MDC 는 스레드마다 따로라서 @Async 스레드로 넘어가면 비어 있다. 작업을 넘길 때 함께 복사한다.
       (Spring Boot 가 TaskDecorator 빈을 @Async 스레드 풀에 붙인다. -> 결제 완료됨 로그에도 requestId, userId 가 남는다.)
       [로그 설계 ② key] 이것이 없으면 결제 완료됨 · 실패됨 로그의 requestId 가 비어, "이 요청의 결제는 어떻게 됐나" 를 requestId 로 거를 수 없다. */
    @Bean
    public TaskDecorator mdcTaskDecorator() {
        // TODO 10. 지금(요청) 스레드의 MDC 를 복사해 두었다가, @Async 스레드에서 작업 전에 넣고 끝나면 지운다.
        //          (MDC.getCopyOfContextMap, MDC.setContextMap, MDC.clear)
        return task -> {
            Map<String, String> mdc = MDC.getCopyOfContextMap();
            return () -> {
                if (mdc != null) {
                    MDC.setContextMap(mdc);
                }
                try {
                    task.run();
                } finally {
                    MDC.clear();
                }
            };
        };
    }
}
