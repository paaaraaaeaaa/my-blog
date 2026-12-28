package com.wanted.lms.payment.presentation.request;

import com.wanted.lms.payment.application.command.PayCommand;
import jakarta.validation.constraints.NotNull;

/* 결제하기 요청 본문. 금액은 받지 않는다. (화면이 보낸 금액을 믿으면 1원에 결제할 수 있다.) */
public record PayRequest(@NotNull Long enrollmentId) {

    public PayCommand toCommand() {
        return new PayCommand(enrollmentId);
    }
}
