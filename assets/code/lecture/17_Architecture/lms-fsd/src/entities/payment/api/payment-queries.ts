import { queryOptions } from "@tanstack/react-query";
import { http } from "@/shared/api";
import type { Payment } from "../model/payment";

// [entities/payment/api] 결제를 읽는 방법 (Query Factory)
// "결제가 끝날 때까지 1초마다 다시 읽기" 는 결제하기 기능의 일이라 여기 두지 않는다. (features/pay-enrollment)
export const paymentQueries = {
  all: () => ["payments"] as const,
  detail: (paymentId: number) =>
    queryOptions({
      queryKey: [...paymentQueries.all(), paymentId],
      queryFn: () => http.get<Payment>(`/payments/${paymentId}`),
    }),
};
