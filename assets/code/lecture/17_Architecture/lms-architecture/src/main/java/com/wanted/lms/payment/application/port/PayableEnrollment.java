package com.wanted.lms.payment.application.port;

/* comment.
 *   결제가 수강 관리에게서 받는 값. 결제에 필요한 것만 있다.
 *     amount  : 결제할 금액 (수강료). 화면이 보낸 금액은 믿지 않는다. 금액은 서버가 정한다.
 *     payable : 지금 결제할 수 있는가. ("신청 상태인가" 를 결제의 말로 옮긴 것. 옮기는 일은 어댑터가 한다.)
 *  */
public record PayableEnrollment(Long enrollmentId, int amount, boolean payable) {
}
