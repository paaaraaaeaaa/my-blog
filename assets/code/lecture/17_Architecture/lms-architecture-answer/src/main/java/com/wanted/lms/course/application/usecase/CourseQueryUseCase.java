package com.wanted.lms.course.application.usecase;

import java.util.Collection;
import java.util.List;

/* [UseCase] 강좌 조회. 화면과 다른 컨텍스트가 함께 쓰는 문이다. */
public interface CourseQueryUseCase {

    List<CourseView> findCourses();

    List<CourseView> findCourses(Collection<Long> courseIds);
}
