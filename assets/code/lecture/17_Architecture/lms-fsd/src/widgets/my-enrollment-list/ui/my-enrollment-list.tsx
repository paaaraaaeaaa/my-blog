"use client";

import Link from "next/link";
import { useQuery } from "@tanstack/react-query";
import { EnrollmentRow, enrollmentQueries } from "@/entities/enrollment";
import { PayEnrollmentButton } from "@/features/pay-enrollment";
import { CURRENT_STUDENT_ID } from "@/shared/config";

// [widgets/my-enrollment-list] 내 수강 목록 블록. entities/enrollment 의 줄 + features/pay-enrollment 의 결제 버튼
export function MyEnrollmentList() {
  const { data: enrollments, isPending, error } = useQuery(enrollmentQueries.byStudent(CURRENT_STUDENT_ID));

  if (isPending) return <p className="text-gray-500">불러오는 중…</p>;
  // 갱신에 실패해도 기존 행을 유지해야 결제 버튼이 보관한 paymentId가 사라지지 않는다.
  if (error && !enrollments) return <p role="alert" className="text-red-600">{error.message}</p>;
  if (enrollments.length === 0) {
    return (
      <p className="text-gray-600">
        아직 신청한 강좌가 없습니다.{" "}
        <Link href="/courses" className="text-blue-600 underline">
          강좌 목록
        </Link>
        에서 신청해 주세요.
      </p>
    );
  }
  return (
    <ul>
      {error && <li role="alert" className="text-red-600">수강 목록을 갱신하지 못했습니다. {error.message}</li>}
      {enrollments.map((enrollment) => (
        <EnrollmentRow
          key={enrollment.enrollmentId}
          enrollment={enrollment}
          actionSlot={
            <PayEnrollmentButton enrollmentId={enrollment.enrollmentId} payable={enrollment.status === "APPLIED"} />
          }
        />
      ))}
    </ul>
  );
}
