package com.wanted.event.section02.event;

import com.wanted.event.common.CommonConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/* section01. 이벤트가 없을 때 : 다른 컨텍스트를 직접 호출 (http/section02.event.http) */
@SpringBootApplication
@Import(CommonConfig.class)
public class Section02Application {

    public static void main(String[] args) {
        SpringApplication.run(Section02Application.class, args);
    }
}
