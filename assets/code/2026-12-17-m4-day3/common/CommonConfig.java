package com.wanted.event.common;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/* comment.
 *   모든 섹션이 함께 쓰는 결제, 수강, 알림 코드는 common 패키지에 둔다.
 *   각 섹션은 @Import(CommonConfig.class) 로 common 패키지를 함께 등록한다.
 *   -> 섹션끼리는 서로의 리스너를 모르기 때문에 섹션마다 독립적으로 실습할 수 있다.
 *  */
@Configuration
@ComponentScan(basePackageClasses = CommonConfig.class)
@EntityScan(basePackageClasses = CommonConfig.class)
@EnableJpaRepositories(basePackageClasses = CommonConfig.class)
public class CommonConfig {
}
