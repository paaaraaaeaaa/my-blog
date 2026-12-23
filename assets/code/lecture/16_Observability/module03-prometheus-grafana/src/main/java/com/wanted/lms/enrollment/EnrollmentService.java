package com.wanted.lms.enrollment;

import com.wanted.lms.course.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    /* 수강 신청하기 -> [정원 확인] -> 수강 신청됨 */
    @Transactional
    public Enrollment apply(Long courseId, String studentName) {
        courseRepository.findForUpdateByCourseId(courseId).orElseThrow().reserveSeat();  // 강좌 행을 잠그고 정원을 확인한다. (동시 신청)
        Enrollment enrollment = enrollmentRepository.save(new Enrollment(courseId, studentName));
        log.info("[수강] 수강 신청됨 - enrollmentId={}", enrollment.getEnrollmentId());
        return enrollment;
    }
}
