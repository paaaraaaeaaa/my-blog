package com.wanted.lms.enrollment.application.command;

/* comment.
 *   [보드] 커맨드 '수강 신청하기' 의 값. HTTP 를 모른다. (Request DTO 는 presentation 에 따로 있다.)
 *   같은 UseCase 를 HTTP 가 아닌 곳(배치, 메시지)에서 불러도 이 Command 를 그대로 쓴다.
 *  */
public record ApplyEnrollmentCommand(Long studentId, Long courseId) {
}
