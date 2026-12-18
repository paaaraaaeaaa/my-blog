package com.wanted.async.section02.flow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/* section02. 결제 시스템을 비동기로 호출하기 (http/section02-flow.http) */
// TODO 1. @Async 가 동작하도록 기능을 켠다.
@SpringBootApplication
@EnableAsync
public class Section02Application {

    public static void main(String[] args) {
        SpringApplication.run(Section02Application.class, args);
    }
}
