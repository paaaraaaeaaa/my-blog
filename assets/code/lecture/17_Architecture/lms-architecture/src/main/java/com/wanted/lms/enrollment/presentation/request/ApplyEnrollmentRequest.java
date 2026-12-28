package com.wanted.lms.enrollment.presentation.request;

import com.wanted.lms.enrollment.application.command.ApplyEnrollmentCommand;
import jakarta.validation.constraints.NotNull;

/* comment.
 *   HTTP 요청 본문의 모양. 여기서는 "값이 왔는가" 만 확인한다. (@NotNull -> 400)
 *   "자리가 있는가" 같은 업무 규칙은 도메인이 확인한다. (강좌의 Course.reserveSeat -> 409)
 *   studentId : 실제 서비스는 로그인 정보(토큰)에서 꺼낸다. 수업에는 로그인이 없어서 본문으로 받는다.
 *  */
public record ApplyEnrollmentRequest(@NotNull Long studentId, @NotNull Long courseId) {

    public ApplyEnrollmentCommand toCommand() {
        return new ApplyEnrollmentCommand(studentId, courseId);
    }
}
