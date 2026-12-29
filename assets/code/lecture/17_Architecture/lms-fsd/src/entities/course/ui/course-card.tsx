import type { ReactNode } from "react";
import { formatWon } from "@/shared/lib";
import { isCourseFull, type Course } from "../model/course";

type Props = {
  course: Course;
  /** 카드 아래의 버튼 자리. 어떤 버튼이 올지 카드는 모른다. (위젯이 채운다.) */
  actionSlot?: ReactNode;
};

// [entities/course/ui] 강좌 한 개를 보여 준다. 보여 주기만 한다.
// "수강 신청" 버튼은 features 의 것이라 여기서 import 할 수 없다. (entities 는 features 보다 아래 레이어)
// 그래서 버튼 자리(actionSlot)만 비워 두고, 위 레이어(widgets)가 끼워 넣는다.
export function CourseCard({ course, actionSlot }: Props) {
  const full = isCourseFull(course);
  return (
    <article className="flex flex-col gap-2 rounded-lg border border-gray-200 p-4">
      <h2 className="font-semibold">{course.title}</h2>
      <p className="text-sm text-gray-600">수강료 {formatWon(course.price)}</p>
      <p className={`text-sm ${full ? "text-red-600" : "text-gray-600"}`}>
        남은 자리 {course.remainingSeats} / {course.capacity}
        {full && " (마감)"}
      </p>
      {actionSlot}
    </article>
  );
}
