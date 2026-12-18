// [예시 코드] 수업 폴더의 NotificationService 에서 TODO 2·3 자리(sendAsync, send)에 @Async 만 붙인 것이다.
// 수업 폴더에 저장된 파일에는 이 두 어노테이션이 없다. (section01/basic/NotificationService.java 와 비교해 보자.)
package com.wanted.async.section01.basic;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/* comment.
 *   알림 발송 (2초 걸리는 작업)
 *   @Async
 *   - 프록시가 메서드 호출을 가로채 스레드 풀에 맡기고, 호출한 쪽은 기다리지 않고 바로 돌아간다.
 *   - 반환 타입은 void 또는 CompletableFuture (결과가 필요할 때)
 *   - void 메서드의 예외는 호출한 쪽에 전달되지 않는다. (스프링이 로그로만 남긴다.)
 *  */
@Slf4j
@Service
public class NotificationService {

    public void sendSync(String to) {
        sleep(2000);
        log.info("[알림] {} 에게 발송 완료", to);
    }

    // TODO 2. 다른 스레드에서 실행한다.
//    @Async 어노테이션은 동기 방식의 메서드 흐름이 아닌 비동기 방식의 메서드 흐름이다를 명시하는 어노테이션이다.
    @Async
    public void sendAsync(String to) {
        sleep(2000);
        log.info("[알림] {} 에게 발송 완료", to);
    }

    // TODO 3. 다른 스레드에서 실행하고 결과를 CompletableFuture 로 돌려준다.
    // 해당 send 메서드는 다른 쓰레드에서 실행되는 비동기 작업이다.
    // 만약 메인 쓰레드에서 비동기 작업의 결과물을 return 받고 싶다면 CompletableFuture<타입> 자료형을 사용하게 된다.
    @Async
    public CompletableFuture<String> send(String channel, String to) {
        sleep(2000);
        log.info("[알림] {} 에게 {} 발송 완료", to, channel);
        return CompletableFuture.completedFuture(channel + " 발송 완료");
    }

    // TODO 4. 다른 스레드에서 실행한다.
    @Async
    public void sendWithError(String to) {
        sleep(500);
        throw new IllegalStateException(to + " 에게 알림 발송 실패");
    }

    /* comment.
     *   [주의] self-invocation
     *   같은 클래스 안에서 this.sendAsync() 로 부르면 프록시를 거치지 않으므로 @Async 가 동작하지 않는다.
     *   -> 요청 스레드에서 2초씩 두 번, 4초가 걸린다. (@Transactional 과 같은 이유)
     *  */
    public void sendTwice(String to) {
        sendAsync(to);
        sendAsync(to);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
