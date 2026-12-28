package com.wanted.lms.global.presentation;

import com.wanted.lms.global.domain.DomainRuleViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

/* comment.
 *   도메인의 예외를 HTTP 상태 코드로 바꾼다. 도메인은 HTTP 를 모르고, 이 번역은 바깥(presentation)의 일이다.
 *   응답 본문은 ProblemDetail (RFC 9457) : { "status": 409, "detail": "정원이 찼습니다. (정원 2명)", ... }
 *  */
@RestControllerAdvice
public class ApiExceptionHandler {

    /* 규칙에 막힌 정상적인 거절 -> 409 Conflict */
    @ExceptionHandler
    public ProblemDetail handle(DomainRuleViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /* 없는 강좌, 없는 수강 -> 404 Not Found */
    @ExceptionHandler
    public ProblemDetail handle(NoSuchElementException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /* [2일차] DB 의 UNIQUE 제약에 걸렸다. (결제 버튼을 두 번 눌렀다 : 수강 한 건에 결제는 한 번) -> 409 Conflict */
    @ExceptionHandler
    public ProblemDetail handle(DataIntegrityViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "이미 처리된 요청입니다. (이 수강은 이미 결제를 시작했습니다.)");
    }
}
