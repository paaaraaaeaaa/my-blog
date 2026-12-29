// [entities/enrollment] 보드의 애그리거트 '수강'. 백엔드의 EnrollmentView 와 같다. (GET /enrollments?studentId=)
//   APPLIED : 수강 신청됨,  APPROVED : 수강 승인됨 (결제 완료됨에 반응),  REJECTED : 수강 거부됨 (결제 실패됨에 반응)
export type EnrollmentStatus = "APPLIED" | "APPROVED" | "REJECTED";

export type Enrollment = {
  enrollmentId: number;
  courseId: number;
  courseTitle: string;
  price: number;
  status: EnrollmentStatus;
  statusLabel: string;
  appliedAt: string;
};
