import { useMutation, useQueryClient } from "@tanstack/react-query";
import { courseQueries } from "@/entities/course";
import { enrollmentQueries } from "@/entities/enrollment";
import { CURRENT_STUDENT_ID } from "@/shared/config";
import { enrollCourse } from "../api/enroll-course";

// [features/enroll-course/model] 수강 신청하기의 상태(보내는 중, 성공, 실패)와 뒤처리
// 읽기는 useQuery, 바꾸기(CUD)는 useMutation. 수강생 ID 는 화면이 아니라 로그인 정보(shared/config)에서 꺼낸다.
export function useEnrollCourse() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (courseId: number) => enrollCourse({ studentId: CURRENT_STUDENT_ID, courseId }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: courseQueries.all() });
      void queryClient.invalidateQueries({ queryKey: enrollmentQueries.all() });
    },
  });
}
