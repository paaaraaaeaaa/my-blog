package com.wanted.lms.course.application.usecase;

import com.wanted.lms.course.domain.model.Course;

/* comment.
 *   조회 결과의 모양 (Read Model). 화면이 필요한 값만 담는다. 도메인 모델(Course)을 밖으로 내보내지 않는다.
 *   Controller 는 이 값을 그대로 JSON 으로 돌려준다.
 *  */
public record CourseView(Long courseId, String title, int price, int capacity, int remainingSeats) {

    public static CourseView from(Course course) {
        return new CourseView(course.getId(), course.getTitle(), course.getPrice(), course.getCapacity(), course.remainingSeats());
    }
}
