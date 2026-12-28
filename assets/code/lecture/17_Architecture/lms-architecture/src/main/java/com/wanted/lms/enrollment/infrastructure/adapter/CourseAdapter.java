package com.wanted.lms.enrollment.infrastructure.adapter;

import com.wanted.lms.course.application.usecase.CourseCommandUseCase;
import com.wanted.lms.course.application.usecase.CourseQueryUseCase;
import com.wanted.lms.enrollment.application.port.CourseInfo;
import com.wanted.lms.enrollment.application.port.CoursePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

/* comment.
 *   [Adapter (나가는 쪽)] CoursePort 를 강좌의 공개 UseCase 로 구현한다. 강좌의 도메인과 저장소는 쓰지 않는다.
 *   강좌가 다른 서버로 나가면 이 클래스만 HTTP 호출로 바꾼다.
 *  */
@Component
@RequiredArgsConstructor
public class CourseAdapter implements CoursePort {

    private final CourseCommandUseCase courseCommandUseCase;
    private final CourseQueryUseCase courseQueryUseCase;

    @Override
    public void reserveSeat(Long courseId) {
        courseCommandUseCase.reserveSeat(courseId);
    }

    @Override
    public void releaseSeat(Long courseId) {
        courseCommandUseCase.releaseSeat(courseId);
    }

    @Override
    public List<CourseInfo> findCourses(Collection<Long> courseIds) {
        return courseQueryUseCase.findCourses(courseIds).stream()
                .map(course -> new CourseInfo(course.courseId(), course.title(), course.price()))
                .toList();
    }
}
