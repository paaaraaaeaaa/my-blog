package com.wanted.event.section04.demo;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ProductService {

    private final AtomicInteger dbCalls = new AtomicInteger();
    private final AtomicInteger version = new AtomicInteger(1);

    public int dbCalls() { return dbCalls.get(); }

    @Cacheable(value = "products", key = "#id")
    public String getProduct(Long id) {
        dbCalls.incrementAndGet();          // 실제 메서드가 실행될 때만 올라간다
        return "상품" + id + "(v" + version.get() + ")";
    }

    @CacheEvict(value = "products", key = "#id")
    public void evict(Long id) { }

    @CachePut(value = "products", key = "#id")
    public String update(Long id) {
        dbCalls.incrementAndGet();
        return "상품" + id + "(v" + version.incrementAndGet() + ")";
    }

    public String viaSelf(Long id) {
        return getProduct(id);              // this.getProduct() -> 프록시를 거치지 않는다
    }
}
