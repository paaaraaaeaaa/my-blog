package com.wanted.lms.enrollment.application.usecase;

import java.util.List;

/* comment.
 *   [UseCase] 수강 조회. 수강 관리가 밖(화면, 다른 컨텍스트)에 여는 조회의 문이다.
 *   [2일차] 결제 컨텍스트는 수강 관리의 Repository 가 아니라 이 문으로만 수강을 읽는다. (결제의 EnrollmentAdapter)
 *  */
public interface EnrollmentQueryUseCase {

    List<EnrollmentView> findEnrollmentsByStudent(Long studentId);

    /* [2일차] 수강 한 건. 없으면 NoSuchElementException */
    EnrollmentView findEnrollment(Long enrollmentId);
}
