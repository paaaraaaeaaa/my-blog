package com.wanted.lms.course;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CourseController {

    private final CourseRepository courseRepository;

    /* comment. LMS 도메인 개발
    *   /courses , /courses/{id} API 는 LMS 도메인 프로젝트의 핵심 API 이다.
    *   -> 개발자 입장에서는 핵심 API 내부에 지표들을 심어 어떤 강의의 접속률이 좋은지, 선택률이 좋은 지를 모니터링 하고자 한다.
    * */

    /* comment.
    *   MeterRegistry 는 Metric(지표) 저장소를 지칭한다.
    * */
    private final MeterRegistry meterRegistry;

    @GetMapping("/courses")
    public List<Course> courses() {

        /* comment.
        *   아래 로직은 시간 측정 지표를 수집하기 위한 코드이다.
        *   지표 수집 코드를 API 내부에 작성하게 되면 모든 API 마다 반복되는 시간 측정 코드가 반복되게 된다.
        *   ---------------
        *   Q1) 모든 API 마다 시간 지표 수집을 하고 싶으면 어떻게 하면 좋을까?
        *   A1) 모든 API 마다 동작하는 로직은 인터셉터, 특정 API 마다 동작하는 로직은 AOP 를 활용!
        * */
//        Timer.Sample timer = Timer.start(meterRegistry);

        return courseRepository.findAll();
    }

    /* 강좌 상세 (수강생이 관심 있는 강좌를 눌러 본다.) */
    @GetMapping("/courses/{courseId}")
    public Course course(@PathVariable Long courseId) {
        return courseRepository.findById(courseId).orElseThrow();
    }
}
