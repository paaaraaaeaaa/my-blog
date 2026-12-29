import { http } from "@/shared/api";

// [features/pay-enrollment/api] 보드의 커맨드 '결제하기' (POST /payments)
// 백엔드는 202 Accepted 로 바로 답한다. "결제를 시작했다. 결과는 아직이다." 금액은 보내지 않는다. (백엔드가 수강료를 안다.)
export type RequestPaymentResponse = { paymentId: number };

export function requestPayment(enrollmentId: number): Promise<RequestPaymentResponse> {
  return http.post<RequestPaymentResponse>("/payments", { enrollmentId });
}
