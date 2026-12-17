package com.wanted.event.section04.demo;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class Publisher {

    public record Done(String msg) {}

    private final ApplicationEventPublisher publisher;

    public Publisher(ApplicationEventPublisher publisher) { this.publisher = publisher; }

    public void publish() { publisher.publishEvent(new Done("hello")); }

    @EventListener
    public void syncListener(Done e) {
        sleep(300);
        System.out.println("  [동기 리스너] 스레드=" + Thread.currentThread().getName());
    }

    @Async
    @EventListener
    public void asyncListener(Done e) {
        sleep(300);
        System.out.println("  [@Async 리스너] 스레드=" + Thread.currentThread().getName());
    }

    private void sleep(long ms) { try { Thread.sleep(ms); } catch (InterruptedException ex) { throw new RuntimeException(ex); } }
}
