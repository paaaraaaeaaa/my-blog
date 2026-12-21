package com.wanted.cache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/* comment.
 *   module03. 캐시 (http/cache.http)
 *   캐시 기능 켜기(@EnableCaching)와 캐시 설정은 CacheConfig 에 있다.
 *  */
@SpringBootApplication
public class Module03CacheApplication {

    public static void main(String[] args) {
        SpringApplication.run(Module03CacheApplication.class, args);
    }
}
