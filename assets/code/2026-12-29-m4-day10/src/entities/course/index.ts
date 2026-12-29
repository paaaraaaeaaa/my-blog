// [Public API] 이 슬라이스가 밖에 보여 주는 것. 밖에서는 "@/entities/course" 로만 가져온다. (안쪽 파일을 직접 가져오지 않는다.)
export { isCourseFull, type Course } from "./model/course";
export { courseQueries } from "./api/course-queries";
export { CourseCard } from "./ui/course-card";
