import { queryOptions } from "@tanstack/react-query";
import { http } from "@/shared/api";
import type { Course } from "../model/course";

// [entities/course/api] 강좌를 읽는 방법을 한곳에 모은다. (Query Factory - FSD 공식 문서의 TanStack Query 가이드)
//   queryKey : 캐시의 이름표. 강좌가 바뀌면 이 이름표로 "다시 읽어라" 고 알린다. (features/enroll-course)
//   queryFn  : 실제로 읽는 함수
// 쓰는 쪽 : useQuery(courseQueries.list())
export const courseQueries = {
  all: () => ["courses"] as const,
  list: () =>
    queryOptions({
      queryKey: [...courseQueries.all(), "list"],
      queryFn: () => http.get<Course[]>("/courses"),
    }),
};
