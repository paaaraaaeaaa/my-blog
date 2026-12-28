package com.wanted.lms.payment.application.command;

/* [보드] 커맨드 '결제하기' 의 값. 금액은 받지 않는다. 금액은 수강 관리에게 물어 서버가 정한다. */
public record PayCommand(Long enrollmentId) {
}
