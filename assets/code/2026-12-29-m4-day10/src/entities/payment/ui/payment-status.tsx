import { Badge, type BadgeTone } from "@/shared/ui";
import type { Payment, PaymentStatus as Status } from "../model/payment";

const STATUS_TONE: Record<Status, BadgeTone> = {
  STARTED: "blue",
  COMPLETED: "green",
  FAILED: "red",
};

// [entities/payment/ui] 결제 결과 한 줄. "결제 중" -> "결제 완료" / "결제 실패 · 한도 초과 (100만 원)"
export function PaymentStatus({ payment }: { payment: Payment }) {
  return (
    <span className="flex items-center gap-2 text-sm">
      <Badge tone={STATUS_TONE[payment.status]}>
        {payment.statusLabel}
        {payment.status === "STARTED" && " …"}
      </Badge>
      {payment.failureReason && <span className="text-red-600">{payment.failureReason}</span>}
    </span>
  );
}
