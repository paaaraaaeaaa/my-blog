package com.wanted.lms.course.application.service;

import com.wanted.lms.course.application.usecase.CourseCommandUseCase;
import com.wanted.lms.course.domain.model.Course;
import com.wanted.lms.course.domain.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

/* 강좌를 잠그고 읽는다 -> 도메인 행위 -> 저장. 부르는 쪽(수강 신청)의 트랜잭션이 있으면 거기에 참여한다. */
@Service
@Transactional
@RequiredArgsConstructor
public class CourseCommandService implements CourseCommandUseCase {

    private final CourseRepository courseRepository;

    @Override
    public void reserveSeat(Long courseId) {
        Course course = getCourseForUpdate(courseId);
        course.reserveSeat();
        courseRepository.save(course);
    }

    @Override
    public void releaseSeat(Long courseId) {
        Course course = getCourseForUpdate(courseId);
        course.releaseSeat();
        courseRepository.save(course);
    }

    private Course getCourseForUpdate(Long courseId) {
        return courseRepository.findByIdForUpdate(courseId)
                .orElseThrow(() -> new NoSuchElementException("강좌가 없습니다. courseId=" + courseId));
    }
}
