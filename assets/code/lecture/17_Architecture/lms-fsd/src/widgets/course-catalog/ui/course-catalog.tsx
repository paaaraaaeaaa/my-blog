"use client";

import type { ReactNode } from "react";
import { useQuery } from "@tanstack/react-query";
import { CourseCard, courseQueries, isCourseFull, type Course } from "@/entities/course";
import { EnrollCourseButton } from "@/features/enroll-course";

// [widgets/course-catalog] 강좌 목록 블록. 아래 레이어의 조각을 조립한다.
//   entities/course 의 카드(보여 주기) + features/enroll-course 의 버튼(행동)
//   카드는 버튼을 import 할 수 없다. (entities 가 features 보다 아래) 그래서 위젯이 카드의 빈자리(actionSlot)에 버튼을 끼운다.
export function CourseCatalog() {
  const { data: courses, isPending, error } = useQuery(courseQueries.list());

  const enrollButton = (course: Course): ReactNode => (
    <EnrollCourseButton courseId={course.courseId} soldOut={isCourseFull(course)} />
  );

  if (isPending) return <p className="text-gray-500">불러오는 중…</p>;
  if (error && !courses) return <p role="alert" className="text-red-600">{error.message}</p>;
  if (courses.length === 0) return <p className="text-gray-600">등록된 강좌가 없습니다.</p>;
  return (
    <div className="grid gap-4 sm:grid-cols-2">
      {error && <p role="alert" className="col-span-full text-red-600">남은 자리를 갱신하지 못했습니다. {error.message}</p>}
      {courses.map((course) => (
        <CourseCard key={course.courseId} course={course} actionSlot={enrollButton(course)} />
      ))}
    </div>
  );
}
