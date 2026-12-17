package com.wanted.event.common.notification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/* comment.
 *   알림 컨텍스트 (가짜 알림 시스템)
 *   PUT /notification/fail-mode?enabled=true 로 장애를 흉내 낸다.
 *  */
@Slf4j
@RestController
public class NotificationSender {

    private boolean failMode;

    @PutMapping("/notification/fail-mode")
    public String failMode(@RequestParam boolean enabled) {
        this.failMode = enabled;
        return "알림 시스템 장애 모드 : " + enabled;
    }

    public void send(String message) {
        if (failMode) {
            throw new IllegalStateException("알림 시스템 장애로 알림을 보내지 못했습니다.");
        }
        log.info("[알림] {}", message);
    }
}
