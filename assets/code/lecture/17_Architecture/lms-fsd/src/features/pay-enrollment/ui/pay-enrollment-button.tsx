"use client";

import { PaymentStatus } from "@/entities/payment";
import { Button } from "@/shared/ui";
import { usePayEnrollment } from "../model/use-pay-enrollment";

type Props = {
  enrollmentId: number;
  /** 신청 상태(APPLIED)의 수강만 결제할 수 있다. (백엔드도 한 번 더 막는다. 화면의 막기는 편의일 뿐이다.) */
  payable: boolean;
};

// [features/pay-enrollment/ui] 결제하기 버튼. 누르면 그 자리에 결제 결과(결제 중 -> 결제 완료 / 결제 실패)를 보여 준다.
export function PayEnrollmentButton({ enrollmentId, payable }: Props) {
  const { pay, isRequesting, payment, error, lookupError, isFetching, retryLookup } = usePayEnrollment();
  if (lookupError) {
    return (
      <div className="flex flex-col items-end gap-1">
        <p role="alert" className="text-sm text-red-600">결제 결과를 확인하지 못했습니다. {lookupError.message}</p>
        <Button disabled={isFetching} onClick={retryLookup}>
          {isFetching ? "조회 중…" : "결제 결과 다시 조회"}
        </Button>
      </div>
    );
  }
  if (payment) return <PaymentStatus payment={payment} />;
  if (!payable) return null;
  return (
    <div className="flex flex-col items-end gap-1">
      <Button disabled={isRequesting} onClick={() => pay(enrollmentId)}>
        {isRequesting ? "결제 요청 중…" : "결제하기"}
      </Button>
      {error && <p role="alert" className="text-sm text-red-600">{error.message}</p>}
    </div>
  );
}
