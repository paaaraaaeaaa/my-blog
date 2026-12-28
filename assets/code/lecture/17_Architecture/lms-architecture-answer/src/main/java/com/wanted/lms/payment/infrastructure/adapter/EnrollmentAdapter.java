package com.wanted.lms.payment.infrastructure.adapter;

import com.wanted.lms.enrollment.application.usecase.EnrollmentQueryUseCase;
import com.wanted.lms.enrollment.application.usecase.EnrollmentView;
import com.wanted.lms.payment.application.port.EnrollmentPort;
import com.wanted.lms.payment.application.port.PayableEnrollment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/* comment.
 *   [Adapter (나가는 쪽)] 결제의 Port(EnrollmentPort)를 수강 관리의 공개 UseCase 로 구현한다.
 *   하는 일은 번역이다. 수강 관리의 말(EnrollmentView, "APPLIED")을 결제의 말(PayableEnrollment, payable)로 바꾼다.
 *   이 번역층이 ACL(Anti-Corruption Layer) 이다. 수강 관리의 모델이 바뀌어도 고칠 곳은 이 클래스 하나다.
 *
 *   수강 관리의 Repository, Enrollment 는 쓰지 않는다. 수강 관리가 공개한 문(EnrollmentQueryUseCase)만 두드린다.
 *   (참고 교안은 상대의 Repository 를 불렀다. 그러면 상대의 저장 방식이 바뀔 때 우리도 흔들린다.)
 *  */
@Component
@RequiredArgsConstructor
public class EnrollmentAdapter implements EnrollmentPort {

    private final EnrollmentQueryUseCase enrollmentQueryUseCase;

    @Override
    public PayableEnrollment getPayableEnrollment(Long enrollmentId) {
        EnrollmentView enrollment = enrollmentQueryUseCase.findEnrollment(enrollmentId);
        return new PayableEnrollment(enrollment.enrollmentId(), enrollment.price(), "APPLIED".equals(enrollment.status()));
    }
}
