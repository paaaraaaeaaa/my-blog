package com.wanted.lms.enrollment.application.usecase;

import com.wanted.lms.enrollment.application.command.ApplyEnrollmentCommand;

/* comment.
 *   [UseCase = 들어오는 Port] 수강 관리 컨텍스트가 밖에 여는 문이다. 보드의 파란 스티커(커맨드)가 메서드가 된다.
 *   Controller 는 이 인터페이스만 안다. 구현(EnrollmentCommandService)이 바뀌어도 Controller 는 그대로다.
 *  */
public interface EnrollmentCommandUseCase {

    /* [보드] 수강생 : 수강 신청하기 -> 수강 신청됨. 만든 수강의 id 를 돌려준다. */
    Long apply(ApplyEnrollmentCommand command);

    /* [2일차] [보드] 시스템 : 수강 승인하기 -> 수강 승인됨. 부르는 곳 : 결제 완료됨을 듣는 PaymentResultListener */
    void approve(Long enrollmentId);

    /* [2일차] [보드] 시스템 : 수강 거부하기 -> 수강 거부됨. 부르는 곳 : 결제 실패됨을 듣는 PaymentResultListener */
    void reject(Long enrollmentId);
}
