package com.wanted.lms.course.application.service;

import com.wanted.lms.course.application.usecase.CourseQueryUseCase;
import com.wanted.lms.course.application.usecase.CourseView;
import com.wanted.lms.course.domain.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CourseQueryService implements CourseQueryUseCase {

    private final CourseRepository courseRepository;

    @Override
    public List<CourseView> findCourses() {
        return courseRepository.findAll().stream().map(CourseView::from).toList();
    }

    @Override
    public List<CourseView> findCourses(Collection<Long> courseIds) {
        return courseRepository.findAllById(courseIds).stream().map(CourseView::from).toList();
    }
}
