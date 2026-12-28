package com.wanted.lms.enrollment.application.service;

import com.wanted.lms.enrollment.application.port.CourseInfo;
import com.wanted.lms.enrollment.application.port.CoursePort;
import com.wanted.lms.enrollment.application.usecase.EnrollmentQueryUseCase;
import com.wanted.lms.enrollment.application.usecase.EnrollmentView;
import com.wanted.lms.enrollment.domain.model.Enrollment;
import com.wanted.lms.enrollment.domain.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

/* comment.
 *   조회는 상태를 바꾸지 않는다. 그래서 커맨드 서비스와 나눈다. (readOnly 트랜잭션)
 *  */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class EnrollmentQueryService implements EnrollmentQueryUseCase {

    private final EnrollmentRepository enrollmentRepository;
    private final CoursePort coursePort;

    @Override
    public List<EnrollmentView> findEnrollmentsByStudent(Long studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        Map<Long, CourseInfo> courses = coursePort.findCourses(enrollments.stream().map(Enrollment::getCourseId).toList())
                .stream().collect(Collectors.toMap(CourseInfo::courseId, Function.identity()));
        return enrollments.stream()
                .map(enrollment -> EnrollmentView.of(enrollment, courses.get(enrollment.getCourseId())))
                .toList();
    }

    @Override
    public EnrollmentView findEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new NoSuchElementException("수강이 없습니다. enrollmentId=" + enrollmentId));
        CourseInfo course = coursePort.findCourses(List.of(enrollment.getCourseId())).getFirst();
        return EnrollmentView.of(enrollment, course);
    }
}
