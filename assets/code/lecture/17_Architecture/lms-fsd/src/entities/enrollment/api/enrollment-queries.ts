import { queryOptions } from "@tanstack/react-query";
import { http } from "@/shared/api";
import type { Enrollment } from "../model/enrollment";

// [entities/enrollment/api] 수강을 읽는 방법 (Query Factory)
export const enrollmentQueries = {
  all: () => ["enrollments"] as const,
  byStudent: (studentId: number) =>
    queryOptions({
      queryKey: [...enrollmentQueries.all(), "student", studentId],
      queryFn: () => http.get<Enrollment[]>(`/enrollments?studentId=${studentId}`),
    }),
};
