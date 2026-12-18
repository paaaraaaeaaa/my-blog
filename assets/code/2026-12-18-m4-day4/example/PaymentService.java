// [예시 코드] 수업 폴더의 section03/retry/PaymentService.java 에서 recheckRequestedPayments() 의 두 줄만 고친 것이다.
// 수업 폴더에 저장된 파일은 findResult() 의 null 을 boolean 으로 바로 받아서 NullPointerException 이 난다. (run-results.txt [F] 참고)
package com.wanted.async.section03.retry;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;

    /* 결제하기 -> 결제 시작됨 (결제 INSERT, REQUESTED) */
    @Transactional
    public Payment start(Long enrollmentId, int amount) {
        Payment payment = paymentRepository.save(new Payment(enrollmentId, amount));
        log.info("[결제] 결제 시작됨 - paymentId={}", payment.getPaymentId());
        return payment;
    }

    /* 결제 시스템 응답 -> 결제 완료됨 / 결제 실패됨 (결제 UPDATE) */
    @Transactional
    public void finish(Long paymentId, boolean approved) {
        paymentRepository.findById(paymentId).orElseThrow().finish(approved);
        log.info("[결제] {} - paymentId={}", approved ? "결제 완료됨" : "결제 실패됨", paymentId);
    }

    @Transactional(readOnly = true)
    public Payment findPayment(Long paymentId) {
        return paymentRepository.findById(paymentId).orElseThrow();
    }

    /* comment.
     *   [ 나중에 재시도 ] 결제 재확인 스케줄러
     *   - @Retryable 은 "지금" 몇 초 안에 다시 해 보는 것이다. 재시도를 다 써도 안 되면, 또는 서버가 꺼지면
     *     결제는 REQUESTED 로 남는다. 이런 결제를 주기적으로 찾아 결제 시스템에 결과를 "조회" 해서 마무리한다.
     *   - 15초 = 재시도에 걸리는 최대 시간보다 넉넉하게 잡는다. (재시도 중인 결제를 건드리지 않기 위해서)
     *
     * comment.
     *   @Scheduled 실행 주기
     *   - fixedDelay = 5000 : 이전 실행이 "끝나고" 5초 뒤에 다시 실행한다. (작업이 길어져도 겹치지 않는다.)
     *   - fixedRate  = 5000 : 이전 실행이 "시작하고" 5초마다 실행한다.
     *   - cron = "0 0 3 * * *" : 매일 새벽 3시처럼 정해진 시각에 실행한다. (초 분 시 일 월 요일)
     *
     * comment.
     *   주의
     *   - 스케줄러 스레드는 기본 1개(scheduling-1)이다. 작업 하나가 오래 걸리면 다른 @Scheduled 작업도 밀린다.
     *     -> spring.task.scheduling.pool.size 로 늘릴 수 있다.
     *   - 서버를 여러 대 띄우면 모든 서버에서 동시에 실행된다. 실무에서는 ShedLock 같은 도구로 한 서버만 실행하게 한다.
     *  */
    // TODO 3. 이전 실행이 끝나고 5초 뒤에 다시 실행한다.
    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void recheckRequestedPayments() {
        // TODO 4. 15초 넘게 REQUESTED 로 남은 결제를 찾는다. (paymentRepository.findByStatusAndRequestedAtBefore)
        // 외부 결제 시스템 지연으로 15초 넘게 요청만 되어 있는 결제 기록을 find
        List<Payment> payments = paymentRepository.findByStatusAndRequestedAtBefore(
                Payment.Status.REQUESTED , LocalDateTime.now().minusSeconds(15)
        );
        for (Payment payment : payments) {
            Boolean result = paymentGateway.findResult(payment.getPaymentId());
            boolean approved = Boolean.TRUE.equals(result);   // 기록이 없으면(null) 실패로 처리한다.
            // 결제 시스템 기록이 없다 == 요청이 도착하지 않았다 == 돈이 빠져나가지 않았다 => 실패이다.
            payment.finish(approved);
            log.info("[결제 재확인] paymentId={}", payment.getPaymentId());
        }

        // TODO 5. 결제마다 결제 시스템에 결과를 조회하고(paymentGateway.findResult), 결과대로 결제를 마무리한다.
        //         기록이 없으면(null) 요청이 도착하지 않은 것이므로 실패로 처리한다.
    }
}
