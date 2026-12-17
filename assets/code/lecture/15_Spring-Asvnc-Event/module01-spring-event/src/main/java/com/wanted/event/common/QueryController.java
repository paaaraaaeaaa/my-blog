package com.wanted.event.common;

import com.wanted.event.common.enrollment.Enrollment;
import com.wanted.event.common.enrollment.EnrollmentRepository;
import com.wanted.event.common.payment.Payment;
import com.wanted.event.common.payment.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/* 실습 결과(DB 에 무엇이 남았는지)를 확인하는 조회 API */
@RestController
@RequiredArgsConstructor
public class QueryController {

    private final EnrollmentRepository enrollmentRepository;
    private final PaymentRepository paymentRepository;

    @GetMapping("/enrollments")
    public List<Enrollment> enrollments() {
        return enrollmentRepository.findAll();
    }

    @GetMapping("/payments")
    public List<Payment> payments() {
        return paymentRepository.findAll();
    }
}
