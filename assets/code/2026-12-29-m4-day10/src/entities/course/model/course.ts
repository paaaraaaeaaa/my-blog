// [entities/course] 보드의 애그리거트(노랑) '강좌' 를 화면에서 다루는 모양. 백엔드의 CourseView 와 같다. (GET /courses)
export type Course = {
  courseId: number;
  title: string;
  price: number;
  capacity: number;
  remainingSeats: number;
};

// 카드와 신청 버튼이 같은 기준으로 마감을 표시한다. 실제 신청 가능 여부는 서버에서 검증한다.
export function isCourseFull(course: Course): boolean {
  return course.remainingSeats <= 0;
}
