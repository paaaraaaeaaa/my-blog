import { http } from "@/shared/api";

// [features/enroll-course/api] 보드의 커맨드(파랑) '수강 신청하기' 를 백엔드에 보낸다. (POST /enrollments)
export type EnrollCourseRequest = { studentId: number; courseId: number };
export type EnrollCourseResponse = { enrollmentId: number };

export async function enrollCourse(request: EnrollCourseRequest): Promise<EnrollCourseResponse> {
  return http.post<EnrollCourseResponse>("/enrollments", request);
}
