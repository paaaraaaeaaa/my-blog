package com.wanted.lms.payment.application.port;

/* comment.
 *   [Port (나가는 쪽)] 결제가 수강 관리에게 바라는 것 : "이 수강을 얼마에 결제할 수 있나?"
 *   결제가 필요한 만큼만, 결제의 말로 적는다. 수강 관리의 Enrollment, EnrollmentStatus 같은 말은 여기 없다.
 *   구현(Adapter) : infrastructure.adapter.EnrollmentAdapter  - 지금은 같은 서버 안의 UseCase 를 부른다.
 *     수강 관리가 다른 서버로 나가면 HTTP 로 부르는 어댑터로 바꾼다. 이 Port 와 결제의 서비스는 그대로다.
 *  */
public interface EnrollmentPort {

    PayableEnrollment getPayableEnrollment(Long enrollmentId);
}
