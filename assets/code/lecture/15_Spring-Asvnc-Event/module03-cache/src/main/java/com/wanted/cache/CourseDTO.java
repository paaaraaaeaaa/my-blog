package com.wanted.cache;

/* comment.
 *   캐시에는 엔티티가 아니라 DTO 를 저장한다.
 *   - 엔티티는 값이 바뀔 수 있는 객체이다. 캐시에서 꺼낸 엔티티를 누군가 수정하면 캐시 안의 값까지 바뀐다.
 *   - record 는 불변 객체이므로 여러 요청이 함께 꺼내 써도 안전하다.
 *  */
public record CourseDTO(Long courseId, String title, int price, int capacity, int enrolledCount, Course.Status status) {

    public static CourseDTO from(Course course) {
        return new CourseDTO(course.getCourseId(), course.getTitle(), course.getPrice(),
                course.getCapacity(), course.getEnrolledCount(), course.getStatus());
    }
}
