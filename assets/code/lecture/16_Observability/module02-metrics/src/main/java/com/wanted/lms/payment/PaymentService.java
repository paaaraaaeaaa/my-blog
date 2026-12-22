package com.wanted.lms.payment;

import com.wanted.lms.course.CourseRepository;
import com.wanted.lms.enrollment.Enrollment;
import com.wanted.lms.enrollment.EnrollmentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
        log.info("[결제] 결제 시작됨 - paymentId={}", payment.getPaymentId());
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
        log.info("[결제] {} - paymentId={}", approved ? "결제 완료됨" : "결제 실패됨", paymentId);
        // TODO 7. 결제 결과를 센다. 결과의 의미(완료 / 실패)는 도메인만 안다. 그래서 AOP 가 아니라 여기서 직접 센다.
        //         (Counter lms.payment.results, 태그 result : completed / failed)
        meterRegistry.counter("lms.payment.results", approved ? "completed" : "failed")
                .increment();
    }
}
