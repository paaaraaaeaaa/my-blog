package com.wanted.lms.metrics;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/* [module02] 외부 시스템을 부르는 메서드에 붙인다. MetricsAspect 가 호출 시간을 잰다. (메서드의 특징 : 느리고, 실패할 수 있다.) */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExternalSystem {

    String value();  // 외부 시스템 이름 -> 메트릭의 system 태그
}
