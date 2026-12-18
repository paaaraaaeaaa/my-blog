package com.wanted.async.section01.basic;

import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

/* 각 요청은 "응답까지 걸린 시간" 을 돌려준다. 콘솔의 스레드 이름과 함께 비교한다. */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/sync")
    public String sync(@RequestParam String to) {
        long start = System.currentTimeMillis();
        notificationService.sendSync(to);
        return "동기 : 응답까지 " + (System.currentTimeMillis() - start) + "ms";
    }

    @PostMapping("/async")
    public String async(@RequestParam String to) {
        long start = System.currentTimeMillis();
        notificationService.sendAsync(to);
        return "비동기 : 응답까지 " + (System.currentTimeMillis() - start) + "ms";
    }

    /* 이메일과 문자를 동시에 보내고, 둘 다 끝나면 결과를 모아서 응답한다. (2초 + 2초가 아니라 2초) */
    @PostMapping("/parallel")
    public String parallel(@RequestParam String to) {
        long start = System.currentTimeMillis();
        // CompletableFuture : 비동기 작업의 결과물(return)
        // 값이 필요할 때 작성할 수 있는 반환 타입이다.
        CompletableFuture<String> email = notificationService.send("이메일", to);
        CompletableFuture<String> sms = notificationService.send("문자", to);
        // email 과 sms 는 미래에 비동기 작업이 완료되면 비동기 작업의 결과가 들어오게 된다.
        // join() : join 메서드는 비동기 작업의 결과물(return) 값이 들어올 때까지 대기한다.
        String result = email.join() + ", " + sms.join();   // join() : 결과가 나올 때까지 기다린다.
        return result + " : 응답까지 " + (System.currentTimeMillis() - start) + "ms";
    }

    @PostMapping("/error")
    public String error(@RequestParam String to) {
        notificationService.sendWithError(to);
        return "요청 성공 (예외는 콘솔 로그에만 남는다.)";
    }

    @PostMapping("/self-invocation")
    public String selfInvocation(@RequestParam String to) {
        long start = System.currentTimeMillis();
        notificationService.sendTwice(to);
        return "self-invocation : 응답까지 " + (System.currentTimeMillis() - start) + "ms";
    }

    /* 한 번에 count 건을 맡겨서 스레드 풀 설정(application.yaml)대로 동작하는지 확인한다. */
    @PostMapping("/bulk")
    public String bulk(@RequestParam int count) {
        int rejected = 0;
        for (int i = 1; i <= count; i++) {
            try {
                notificationService.sendAsync("수강생" + i);
            } catch (TaskRejectedException e) {
                rejected++;
            }
        }
        return count + "건 중 " + (count - rejected) + "건 접수, " + rejected + "건 거절";
    }
}
