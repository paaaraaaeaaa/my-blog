package com.wanted.lms.payment.application.port;

/* comment.
 *   [Port (나가는 쪽)] [보드의 분홍 스티커] 외부 시스템 '결제 시스템(PG)' 에게 바라는 것 : "이 금액을 결제해 달라"
 *   구현(Adapter) : infrastructure.gateway.FakePaymentGatewayAdapter (수업용 흉내)
 *     진짜 PG 사(토스페이먼츠, KG 이니시스 ...)를 붙일 때는 그 회사의 API 를 부르는 어댑터를 새로 만든다. 서비스는 그대로다.
 *  */
public interface PaymentGatewayPort {

    PaymentResult pay(Long paymentId, int amount);

    /* 결제 시스템의 답. 실패하면 사유가 있다. */
    record PaymentResult(boolean approved, String failureReason) {

        public static PaymentResult approve() {
            return new PaymentResult(true, null);
        }

        public static PaymentResult reject(String reason) {
            return new PaymentResult(false, reason);
        }
    }
}
