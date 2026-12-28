package com.wanted.lms.global.domain;

/* comment.
 *   도메인 규칙을 어겼다. (예 : 정원이 찼다.)
 *   도메인은 HTTP 를 모른다. 이 예외가 409 Conflict 가 되는 것은 바깥(global.presentation.ApiExceptionHandler)이 정한다.
 *  */
public class DomainRuleViolationException extends RuntimeException {

    public DomainRuleViolationException(String message) {
        super(message);
    }
}
