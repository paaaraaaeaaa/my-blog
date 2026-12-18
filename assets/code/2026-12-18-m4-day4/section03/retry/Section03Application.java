package com.wanted.async.section03.retry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/* section03. 재시도와 스케줄링 (http/section03-retry.http) */
@EnableAsync
// TODO 1. @Retryable 과 @Scheduled 가 동작하도록 기능을 켠다.
@EnableScheduling       // @Scheduled
@EnableResilientMethods // @Retryable
@SpringBootApplication
public class Section03Application {

    public static void main(String[] args) {
        SpringApplication.run(Section03Application.class, args);
    }
}
