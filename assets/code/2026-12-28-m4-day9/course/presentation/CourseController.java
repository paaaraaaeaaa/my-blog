package com.wanted.lms.course.presentation;

import com.wanted.lms.course.application.usecase.CourseQueryUseCase;
import com.wanted.lms.course.application.usecase.CourseView;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/* comment.
 *   [Adapter (들어오는 쪽)] HTTP 요청을 UseCase 호출로 바꾼다. Controller 는 판단하지 않는다.
 *  */
@RestController
@RequiredArgsConstructor
public class CourseController {

    private final CourseQueryUseCase courseQueryUseCase;

    /* [조회 1] 수강 신청할 강좌 목록 (남은 자리 포함) */
    @GetMapping("/courses")
    public List<CourseView> courses() {
        return courseQueryUseCase.findCourses();
    }
}
