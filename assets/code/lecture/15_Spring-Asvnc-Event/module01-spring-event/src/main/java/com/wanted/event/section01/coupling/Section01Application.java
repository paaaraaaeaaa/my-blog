package com.wanted.event.section01.coupling;

import com.wanted.event.common.CommonConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/* section01. 이벤트가 없을 때 : 다른 컨텍스트를 직접 호출 (http/section01-coupling.http) */
@SpringBootApplication
@Import(CommonConfig.class)
public class Section01Application {

    public static void main(String[] args) {
        SpringApplication.run(Section01Application.class, args);
    }
}
