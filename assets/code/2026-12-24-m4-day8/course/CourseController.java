package com.wanted.lms.course;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CourseController {

    private final CourseRepository courseRepository;

    @GetMapping("/courses")
    public List<Course> courses() {
        return courseRepository.findAll();
    }

    /* 강좌 상세 (수강생이 관심 있는 강좌를 눌러 본다.) */
    @GetMapping("/courses/{courseId}")
    public Course course(@PathVariable Long courseId) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        // [로그 설계 ① 레벨 · ② key] 행동 로그는 INFO, key 는 event + courseId (+ MDC 의 userId) 세 개면 된다.
        //   가장 자주 남는 로그라 한 줄을 작게 둔다. (강좌 정보를 통째로 넣지 않는다. courseId 만 있으면 DB 에서 찾는다.)
        //   이 세 key 로 "수강생 × 강좌" 표와 강좌별 조회 -> 신청 전환율을 센다. (LMS 로그 대시보드 3줄)
        // TODO 9. 행동 로그 : 누가(userId, MDC) 어떤 강좌를 봤나. 추천 시스템의 학습 데이터가 된다.
        //         (log.atInfo().addKeyValue : event = "강좌 조회됨", courseId)
        log.atInfo().addKeyValue("event", "강좌 조회됨").addKeyValue("courseId", courseId)
                .log("[강좌] 강좌 조회됨 - courseId={}", courseId);
        return course;
    }
}
