"use client";

import { Button } from "@/shared/ui";
import { useEnrollCourse } from "../model/use-enroll-course";

type Props = { courseId: number; soldOut: boolean };

// [features/enroll-course/ui] 수강 신청 버튼. 강좌 카드를 모른다. (카드 안에 끼우는 일은 widgets 가 한다.)
export function EnrollCourseButton({ courseId, soldOut }: Props) {
  const { mutate, isPending, isSuccess, error } = useEnrollCourse();
  return (
    <div className="flex flex-col gap-1">
      <Button disabled={soldOut || isPending || isSuccess} onClick={() => mutate(courseId)}>
        {isSuccess ? "신청 완료" : isPending ? "신청 중…" : soldOut ? "마감" : "수강 신청"}
      </Button>
      {error && <p role="alert" className="text-sm text-red-600">{error.message}</p>}
    </div>
  );
}
