package com.wanted.async.section01.basic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/* comment.
 *   section01. @Async 기본 (http/section01-basic.http)
 *   @EnableAsync : @Async 가 붙은 메서드를 스레드 풀의 다른 스레드에서 실행하도록 기능을 켠다.
 *  */
// TODO 1. @Async 가 동작하도록 기능을 켠다.
@SpringBootApplication
@EnableAsync
public class Section01Application {

    public static void main(String[] args) {
        SpringApplication.run(Section01Application.class, args);
    }
}
