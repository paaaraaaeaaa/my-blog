package com.wanted.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/* comment.
 *   @EnableCaching : @Cacheable, @CachePut, @CacheEvict 를 동작하게 한다.
 *   - 캐시 저장소(CacheManager)는 스프링 부트가 클래스패스를 보고 고른다.
 *     Caffeine 이 있으면 CaffeineCacheManager (아래 Caffeine 빈으로 만료 시간, 최대 개수 설정)
 *     없으면 ConcurrentMapCacheManager (HashMap 같은 저장소, 만료 기능이 없다.)
 *
 *  comment.
 *   Caffeine 캐시 설정 : 스프링 부트는 아래 빈으로 모든 캐시("availableCourses", "course")를 만든다.
 *   - application.yaml 의 spring.cache.caffeine.spec 으로도 설정할 수 있지만 (spec 이 있으면 이 빈은 무시된다.)
 *     캐시가 지워지는 순간을 콘솔에 찍으려면 removalListener 가 필요해서 자바 코드로 설정한다.
 *
 *  comment.
 *   TTL(Time To Live) : 캐시에 저장된 값이 살아 있는 시간
 *   - expireAfterWrite  : 저장(put)한 뒤 정해진 시간이 지나면 만료 -> 조회를 아무리 많이 해도 10초 뒤에는 DB 를 다시 본다.
 *   - expireAfterAccess : 마지막으로 읽은 뒤 정해진 시간이 지나면 만료 -> 계속 읽히는 값은 만료되지 않아 옛날 값이 오래 남을 수 있다.
 *   - TTL 이 짧으면 DB 조회가 늘고, 길면 DB 와 다른 옛날 값이 오래 보인다. 데이터가 얼마나 자주 바뀌는지 보고 정한다.
 *  */
@Slf4j
@Configuration
// TODO 1. 캐시 어노테이션이 동작하도록 기능을 켠다.
@EnableCaching
public class CacheConfig {

    @Bean
    public Caffeine<Object, Object> caffeine() {
        return Caffeine.newBuilder()
                .maximumSize(100)                           // 최대 100개. 넘으면 오래 안 쓴 것부터 지운다. (cause=SIZE)
                .expireAfterWrite(Duration.ofSeconds(30))   // TTL : 저장하고 30초가 지나면 만료 (cause=EXPIRED)   (캐시 설정에서 만료 설정이 매우 중요!)
                /* Caffeine 은 만료된 값을 다음에 캐시를 사용할 때 정리한다.
                 * scheduler 를 넣으면 만료 시간이 되는 순간 바로 지우므로 콘솔에서 10초를 확인할 수 있다. */
                .scheduler(Scheduler.systemScheduler())
                /* 캐시에서 값이 지워질 때마다 실행된다. cause 로 지워진 이유를 알 수 있다.
                 *   EXPIRED  : TTL 만료
                 *   EXPLICIT : @CacheEvict 로 지움
                 *   REPLACED : @CachePut 으로 새 값으로 덮어씀 */
                .removalListener((key, value, cause) ->
                        log.info("[캐시 삭제] key={}, cause={}", key, cause));
    }
}
