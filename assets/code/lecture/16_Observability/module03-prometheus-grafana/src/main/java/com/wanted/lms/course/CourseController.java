package com.wanted.lms.course;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
        return courseRepository.findById(courseId).orElseThrow();
    }
}
