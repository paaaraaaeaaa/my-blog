package com.wanted.async.section02.flow;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/* comment.
 *   보드의 Hot Spot : "결제 시스템 응답이 늦거나 실패하면 수강은 어떻게 되나요?"
 *   -> 수강생을 3초 동안 기다리게 하지 않는다.
 *      결제 시작됨까지만 저장하고 바로 응답(202 Accepted)한 뒤, 결제 시스템은 다른 스레드에서 호출한다.
 *      결과는 GET /payments/{paymentId} 로 확인한다. (polling)
 *
 *   - 결제 시작됨 -> 결제 시스템 호출은 결제 컨텍스트 안의 일이므로 이벤트를 쓰지 않는다.
 *   - start() 의 트랜잭션이 커밋된 뒤에 결제 시스템을 호출한다.
 *     (커밋 전에 다른 스레드가 결제를 조회하면 아직 저장되지 않은 결제라 찾을 수 없다.)
 *
 *   [생각해 볼 것] 결제 시스템 응답을 기다리는 중에 서버가 꺼지면?
 *   - 메모리에서 기다리던 작업은 사라지고 결제는 REQUESTED 로 남는다.
 *   - 일정 시간 이상 REQUESTED 로 남은 결제를 스케줄러가 결제 시스템에 다시 확인해서 보완한다. -> section03
 *  */
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentGateway paymentGateway;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Payment pay(@RequestParam Long enrollmentId, @RequestParam int amount) {
        Payment payment = paymentService.start(enrollmentId, amount);           // 1. 결제 시작됨 (커밋까지 끝남)

        // 위 코드는 외부 결제 시스템을 호출하기 전
        // 우리 서비스 내부에 결제 이력을 DB 에 Insert 한다.

        // TODO 3. 결제 시스템을 호출하고(paymentGateway.approve), 응답이 오면 결과를 반영한다.(paymentService.finish)
        paymentGateway.approve(payment.getPaymentId() , payment.getAmount())
                // approve() 함수는 비동기 함수로서 작업 결과를 boolean 타입으로 return
                // thenAccept() 함수는 비동기 작업이 끝난 후 적용 할 것들을 작성하게 된다.
                // 현재 아래 코드는 비동기 작업 종료 후 전달 되는 true/false 값을 통해
                // 결제 이력을 update 하는 용도로 사용 할 것이다.
                .thenAccept(approved -> paymentService.finish(payment.getPaymentId(), approved));  // approve() 비동기 작업의 결과가 도착하면 반영하는 메서드

        return payment;                                                          // 4. 기다리지 않고 바로 응답
    }

    @GetMapping("/{paymentId}")
    public Payment payment(@PathVariable Long paymentId) {
        return paymentService.findPayment(paymentId);
    }
}