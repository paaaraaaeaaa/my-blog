package com.wanted.event.section04.demo;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncService {

    @Async
    public void work(String label) {
        sleep(300);
        System.out.println("  [work:" + label + "] 실행 스레드=" + Thread.currentThread().getName());
    }

    public void outer() {
        inner();   // this.inner() -> 프록시를 거치지 않는다
    }

    @Async
    public void inner() {
        sleep(300);
        System.out.println("  [inner] 실행 스레드=" + Thread.currentThread().getName());
    }

    private void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { throw new RuntimeException(e); } }
}
