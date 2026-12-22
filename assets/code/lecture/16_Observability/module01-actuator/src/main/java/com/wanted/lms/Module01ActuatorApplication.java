package com.wanted.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/* comment.
 *   module01. Actuator - 서버 밖에서 서버 안을 보는 창 (http/actuator.http)
 *   지난 수업 LMS 의 핵심 흐름만 남겼다.
 *     강좌 목록 / 수강 신청하기 -[정원 확인]-> 수강 신청됨 / 결제하기 -> [결제 시스템 3초, @Async] -> 결제 완료됨 -> 수강 승인됨
 *   이번 모듈에서 더한 것은 [module01] 로 표시했다.
 *  */
@EnableAsync
@SpringBootApplication
public class Module01ActuatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(Module01ActuatorApplication.class, args);
    }
}
