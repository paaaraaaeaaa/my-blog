package com.wanted.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/* comment.
 *   module02. 메트릭 - 무엇을, 어디서 셀 것인가 (http/metrics.http)
 *   metrics 패키지 : 도메인 코드를 고치지 않고 메트릭을 붙인다.
 *     Interceptor          lms.api{domain, api, status}             모든 API 요청 수와 시간 (도메인별)
 *     AOP (패키지)          lms.command{domain, command, exception}  서비스 메서드 = 보드의 Command 시간 (도메인별)
 *     AOP (@ExternalSystem) lms.external{system, exception}          외부 시스템 호출 시간 (메서드 특징별)
 *     RestControllerAdvice lms.api.errors{domain, status, exception} 오류 수 -> 오류율
 *   도메인 코드에 직접 : lms.payment.results{result} (결제 완료됨 / 실패됨 - 결과의 의미는 도메인만 안다.)
 *   이번 모듈에서 더한 것은 [module02] 로 표시했다.
 *  */
@EnableAsync
@SpringBootApplication
public class Module02MetricsApplication {

    public static void main(String[] args) {
        SpringApplication.run(Module02MetricsApplication.class, args);
    }
}
