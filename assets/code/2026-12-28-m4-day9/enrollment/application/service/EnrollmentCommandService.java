package com.wanted.lms.enrollment.application.service;

import com.wanted.lms.enrollment.application.command.ApplyEnrollmentCommand;
import com.wanted.lms.enrollment.application.port.CoursePort;
import com.wanted.lms.enrollment.application.usecase.EnrollmentCommandUseCase;
import com.wanted.lms.enrollment.domain.model.Enrollment;
import com.wanted.lms.enrollment.domain.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.NoSuchElementException;

/* comment.
 *   [Application Service] UseCase 하나의 흐름을 조립한다. 규칙은 도메인이 판단하고, 서비스는 순서만 정한다.
 *   강좌는 CoursePort 로만, 저장소는 EnrollmentRepository 로만 만난다. 둘 다 인터페이스(Port)다.
 *   트랜잭션 경계도 여기다. "자리 잡기" 와 "수강 저장" 은 함께 성공하거나 함께 실패한다.
 *  */
@Service
@Transactional
@RequiredArgsConstructor
public class EnrollmentCommandService implements EnrollmentCommandUseCase {

    private final CoursePort coursePort;
    private final EnrollmentRepository enrollmentRepository;
    private final Clock clock;

    @Override
    public Long apply(ApplyEnrollmentCommand command) {
        /* comment.
        *   수강을 하기 위해서는 강의의 정원을 우선적으로 확인해야 한다.
        *   여기서 생각해야 하는 점.
        *   1. 수강과 강의는 별도의 바운디드 컨텍스트이다. (다른 생명주기)
        *   - 다른 바운디드 컨텍스트 끼리의 직접적인 의존은 반드시 피해야 한다.
        *   - 직접적인 의존을 하는 순간 향후 서비스 규모가 커짐에 따라 MSA(Micro Service Architecture) 를 도입하고자 할 때 대형 사고가 발생한다.
        *   2. interface 를 활용해서 구현체를 숨겨 결합도를 최소화한다.
        *   - port / adapter 구조 활용
        *   3. event 를 활용
        *   - event 발행과 event 구독 형태로 결합도 분리
        * */
        coursePort.reserveSeat(command.courseId());
        Enrollment enrollment = Enrollment.apply(command.courseId(), command.studentId(), clock.instant());
        return enrollmentRepository.save(enrollment).getId();
    }

    /* [2일차] 결제 완료됨 -> 수강 승인하기. 수강 관리는 결제가 어떻게 이뤄졌는지 모른다. "승인하라" 는 자기 커맨드만 안다. */
    @Override
    public void approve(Long enrollmentId) {
        Enrollment enrollment = getEnrollment(enrollmentId);
        enrollment.approve();
        enrollmentRepository.save(enrollment);
    }

    /* [2일차] 결제 실패됨 -> 수강 거부하기 */
    @Override
    public void reject(Long enrollmentId) {
        Enrollment enrollment = getEnrollment(enrollmentId);
        enrollment.reject();
        enrollmentRepository.save(enrollment);
        coursePort.releaseSeat(enrollment.getCourseId());
    }

    private Enrollment getEnrollment(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("수강이 없습니다. enrollmentId=" + enrollmentId));
    }
}
