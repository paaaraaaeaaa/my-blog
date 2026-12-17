package com.wanted.event.section04.demo;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

// [예시 코드] 수업 코드가 아니다. @Async 와 @Cacheable 의 동작을 확인하려고 따로 만든 확인용 코드.
@SpringBootApplication
@EnableAsync
@EnableCaching
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    ApplicationRunner run(AsyncService asyncService, ProductService productService, Publisher publisher) {
        return args -> {
            System.out.println("##### [1] @Async 호출 (프록시를 거치는 외부 호출)");
            long t = System.currentTimeMillis();
            asyncService.work("외부호출");
            System.out.println("호출 반환까지 " + (System.currentTimeMillis() - t) + "ms, 호출한 스레드=" + Thread.currentThread().getName());
            Thread.sleep(600);

            System.out.println("##### [2] @Async self-invocation (같은 클래스 안에서 this 로 호출)");
            t = System.currentTimeMillis();
            asyncService.outer();
            System.out.println("호출 반환까지 " + (System.currentTimeMillis() - t) + "ms");
            Thread.sleep(600);

            System.out.println("##### [3] 이벤트: 동기 리스너 vs @Async 리스너");
            t = System.currentTimeMillis();
            publisher.publish();
            System.out.println("publishEvent 반환까지 " + (System.currentTimeMillis() - t) + "ms");
            Thread.sleep(800);

            System.out.println("##### [4] @Cacheable");
            System.out.println("1회차 -> " + productService.getProduct(1L) + " (DB 조회 횟수=" + productService.dbCalls() + ")");
            System.out.println("2회차 -> " + productService.getProduct(1L) + " (DB 조회 횟수=" + productService.dbCalls() + ")");
            System.out.println("다른 키(2L) -> " + productService.getProduct(2L) + " (DB 조회 횟수=" + productService.dbCalls() + ")");
            System.out.println("##### [5] @CacheEvict 뒤 다시 조회");
            productService.evict(1L);
            System.out.println("evict 뒤 1L -> " + productService.getProduct(1L) + " (DB 조회 횟수=" + productService.dbCalls() + ")");
            System.out.println("##### [6] @CachePut");
            System.out.println("put -> " + productService.update(1L) + " (DB 조회 횟수=" + productService.dbCalls() + ")");
            System.out.println("put 뒤 1L -> " + productService.getProduct(1L) + " (DB 조회 횟수=" + productService.dbCalls() + ")");
            System.out.println("##### [7] @Cacheable self-invocation");
            int before = productService.dbCalls();
            productService.viaSelf(3L); productService.viaSelf(3L);
            System.out.println("viaSelf 2번 호출 -> DB 조회 " + (productService.dbCalls() - before) + "회 (캐시가 적용되면 1회)");
            System.exit(0);
        };
    }
}
