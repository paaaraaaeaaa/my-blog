// [entities/payment] 보드의 애그리거트 '결제'. 백엔드의 PaymentView 와 같다. (GET /payments/{paymentId})
//   STARTED : 결제 시작됨 (결제 시스템의 답을 기다린다.),  COMPLETED : 결제 완료됨,  FAILED : 결제 실패됨
export type PaymentStatus = "STARTED" | "COMPLETED" | "FAILED";

export type Payment = {
  paymentId: number;
  enrollmentId: number;
  amount: number;
  status: PaymentStatus;
  statusLabel: string;
  failureReason: string | null;
};
