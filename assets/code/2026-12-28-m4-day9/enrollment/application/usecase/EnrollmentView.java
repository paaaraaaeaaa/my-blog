package com.wanted.lms.enrollment.application.usecase;

import com.wanted.lms.enrollment.application.port.CourseInfo;
import com.wanted.lms.enrollment.domain.model.Enrollment;

import java.time.Instant;

/* comment.
 *   조회 결과의 모양 (Read Model). 수강에는 강좌 이름과 수강료가 없어서 강좌와 합쳐 만든다.
 *   status 는 enum 이 아니라 글자("APPLIED")로 내보낸다. 밖(화면, 다른 컨텍스트)이 도메인의 enum 클래스를 알지 않아도 되게 한다.
 *  */
public record EnrollmentView(Long enrollmentId, Long courseId, String courseTitle, int price,
                             String status, String statusLabel, Instant appliedAt) {

    public static EnrollmentView of(Enrollment enrollment, CourseInfo course) {
        return new EnrollmentView(enrollment.getId(), course.courseId(), course.title(), course.price(),
                enrollment.getStatus().name(), enrollment.getStatus().label(), enrollment.getAppliedAt());
    }
}
