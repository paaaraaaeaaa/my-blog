import { useEffect } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { courseQueries } from "@/entities/course";
import { enrollmentQueries } from "@/entities/enrollment";
import { paymentQueries } from "@/entities/payment";
import { requestPayment } from "../api/request-payment";

// [features/pay-enrollment/model] 결제하기 -> 결제 결과 기다리기 -> 결과가 나오면 내 수강 다시 읽기
//
//   백엔드에서 일어나는 일 (보드)
//     결제하기 -> 결제 시작됨 -> (2초) 결제 시스템 -> 결제 완료됨 / 결제 실패됨 -> [수강 관리] 수강 승인됨 / 수강 거부됨
//   화면은 결제하기의 답(202)만 받는다. 그 뒤의 일은 백엔드가 이벤트로 이어 간다. 화면은 결과를 다시 물어서 안다.
export function usePayEnrollment() {
  const queryClient = useQueryClient();
  const request = useMutation({ mutationFn: requestPayment });
  const paymentId = request.data?.paymentId;

  // POST가 접수된 뒤에는 같은 결제 번호로 GET만 재시도한다.
  const { data: payment, error: lookupError, refetch, isFetching } = useQuery({
    ...paymentQueries.detail(paymentId ?? 0),
    enabled: paymentId !== undefined,
    retry: false,
    refetchInterval: (query) => (
      query.state.status === "error" || query.state.data?.status !== "STARTED" ? false : 1000
    ),
  });

  const finished = payment !== undefined && payment.status !== "STARTED";
  useEffect(() => {
    if (!finished) return;
    const timer = setTimeout(() => {
      void queryClient.invalidateQueries({ queryKey: enrollmentQueries.all() });
      void queryClient.invalidateQueries({ queryKey: courseQueries.all() });
    }, 300);
    return () => clearTimeout(timer);
  }, [finished, queryClient]);

  return {
    pay: request.mutate,
    isRequesting: request.isPending || (request.isSuccess && !payment && !lookupError),
    lookupError,
    isFetching,
    retryLookup: () => void refetch(),
    payment,
    error: request.error,
  };
}
