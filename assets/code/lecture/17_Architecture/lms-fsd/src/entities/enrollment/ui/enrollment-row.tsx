import type { ReactNode } from "react";
import { Badge, type BadgeTone } from "@/shared/ui";
import { formatDateTime, formatWon } from "@/shared/lib";
import type { Enrollment, EnrollmentStatus } from "../model/enrollment";

const STATUS_TONE: Record<EnrollmentStatus, BadgeTone> = {
  APPLIED: "gray",
  APPROVED: "green",
  REJECTED: "red",
};

type Props = {
  enrollment: Enrollment;
  /** 오른쪽 버튼 자리. (위젯이 결제 버튼을 끼워 넣는다.) */
  actionSlot?: ReactNode;
};

// [entities/enrollment/ui] 수강 한 건. 상태에 어떤 색을 쓸지는 수강을 아는 이 슬라이스가 정한다.
export function EnrollmentRow({ enrollment, actionSlot }: Props) {
  return (
    <li className="flex items-center justify-between gap-4 border-b border-gray-100 py-3">
      <div className="flex flex-col gap-1">
        <div className="flex items-center gap-2">
          <span className="font-medium">{enrollment.courseTitle}</span>
          <Badge tone={STATUS_TONE[enrollment.status]}>{enrollment.statusLabel}</Badge>
        </div>
        <span className="text-xs text-gray-500">
          {formatWon(enrollment.price)} · 신청 {formatDateTime(enrollment.appliedAt)} · 수강번호 {enrollment.enrollmentId}
        </span>
      </div>
      {actionSlot}
    </li>
  );
}
