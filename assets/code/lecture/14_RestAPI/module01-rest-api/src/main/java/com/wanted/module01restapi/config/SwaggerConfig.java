package com.wanted.module01restapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    /*
    *   프로젝트 생성 시 추가한 Spring Doc 관련 객체
    *   해당 객체를 Bean 으로 등록하면 Swagger 라는 웹 UI API 테스트기가 동작하게 된다.
    *   해당 Bean 을 등록하게 되면 인터넷 브라우저에 localhost:8080/swagger-ui/index.html url 로 접근하면 API 명세서가 보이게 된다.
    * */
    @Bean
    public OpenAPI OpenAPI() {
        return new  OpenAPI()
                .components(new Components())
                .info(apiInfo());
    }

    private Info apiInfo() {
        return new Info()
                .title("예매 API 명세서")
                .description("예매 조회·등록·수정·취소 API 문서입니다. 각 항목을 펼쳐 요청과 응답을 확인하고 직접 호출해 볼 수 있습니다.")
                .version("1.0.0");
    }

}
