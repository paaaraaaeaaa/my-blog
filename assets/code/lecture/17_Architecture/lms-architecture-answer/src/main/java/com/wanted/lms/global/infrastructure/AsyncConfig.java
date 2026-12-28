package com.wanted.lms.global.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/* comment.
 *   [2일차] @Async 를 켠다. 이벤트를 듣는 쪽(PaymentStartedEventHandler, PaymentResultListener)이 요청 스레드가 아닌 스레드에서 돈다.
 *   스레드 풀은 Spring Boot 기본값(applicationTaskExecutor)을 쓴다. 이름은 application.yaml 의 thread-name-prefix (lms-async-)
 *  */
@Configuration
@EnableAsync
public class AsyncConfig {
}
