package com.wanted.lms.payment;

import com.wanted.lms.course.CourseRepository;
import com.wanted.lms.enrollment.Enrollment;
import com.wanted.lms.enrollment.EnrollmentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.event.Level;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final MeterRegistry meterRegistry;  // [module02]

    /* 결제하기 -> 결제 시작됨 (결제 금액은 강좌의 수강료) */
    @Transactional
    public Payment start(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId).orElseThrow();
        int price = courseRepository.findById(enrollment.getCourseId()).orElseThrow().getPrice();
        Payment payment = paymentRepository.save(new Payment(enrollmentId, price));
        log.atInfo().addKeyValue("event", "결제 시작됨")  // [module04]
                .addKeyValue("paymentId", payment.getPaymentId()).addKeyValue("enrollmentId", enrollmentId)
                .addKeyValue("courseId", enrollment.getCourseId())
                .log("[결제] 결제 시작됨 - paymentId={}", payment.getPaymentId());
        return payment;
    }

    /* 결제 시스템 응답 -> 결제 완료됨 (-> 수강 승인됨) / 결제 실패됨 (수강은 신청 상태로 남고 다시 결제할 수 있다.) */
    @Transactional
    public void finish(Long paymentId, boolean approved) {
        Payment payment = paymentRepository.findById(paymentId).orElseThrow();
        Enrollment enrollment = enrollmentRepository.findById(payment.getEnrollmentId()).orElseThrow();
        payment.finish(approved);
        if (approved) {
            enrollment.approve();
        }
        // [로그 설계 ① 레벨] 레벨 = 중요도 = 누가 움직여야 하나. 레벨을 잘못 고르면 필터와 알람이 틀린다.
        //   ERROR : 우리 코드가 잘못됐다. 사람이 고쳐야 한다.         -> 알람 ③ 서버 오류 로그가 1건부터 울린다.
        //   WARN  : 예상한 실패. 하나는 괜찮지만 많아지면 문제다.     -> 비율은 메트릭 알람 ① 결제 성공률이 본다.
        //   INFO  : 정상 업무 기록. 세어서 데이터로 쓴다. (퍼널, 매출)   DEBUG : 개발 PC 에서만 (application.yaml)
        //   결제 실패를 ERROR 로 남기면 결제사가 거절할 때마다 알람 ③ 이 울리고, 진짜 서버 오류가 그 사이에 묻힌다.
        // TODO 5. 결과를 JSON 필드로 남긴다. 완료는 INFO, 실패는 WARN (log.atLevel : event, paymentId, enrollmentId, courseId, amount)
        //         결제 실패는 우리 코드의 오류(ERROR)가 아니라 결제 시스템이 거절한 것이다.
//        log.info("[결제] {} - paymentId={}", approved ? "결제 완료됨" : "결제 실패됨", paymentId);
        String event = approved ? "결제 완료됨" : "결제 실패됨";
        log.atLevel(approved ? Level.INFO : Level.WARN).addKeyValue("event", event)
                .addKeyValue("paymentId", paymentId).addKeyValue("enrollmentId", payment.getEnrollmentId())
                .addKeyValue("courseId", enrollment.getCourseId()).addKeyValue("amount", payment.getAmount())
                .log("[결제] {} - paymentId={}", event, paymentId);


        // [module02] Counter : 결제 결과의 의미(완료 / 실패)는 도메인만 안다. 그래서 AOP 가 아니라 여기서 직접 센다.
        meterRegistry.counter("lms.payment.results", "result", approved ? "completed" : "failed").increment();
    }
}
