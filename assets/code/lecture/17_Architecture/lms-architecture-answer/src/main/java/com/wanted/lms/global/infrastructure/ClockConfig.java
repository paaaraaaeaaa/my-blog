package com.wanted.lms.global.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/* comment.
 *   "지금 몇 시인가" 도 바깥 세부사항이다. Application Service 는 Clock 으로 시각을 구해 도메인에 넘긴다.
 *   테스트에서는 Clock.fixed(...) 로 바꿔 끼워 시각을 고정할 수 있다.
 *  */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
