package com.wanted.lms.enrollment.domain.repository;

import com.wanted.lms.enrollment.domain.model.Enrollment;

import java.util.List;
import java.util.Optional;

/* comment.
 *   [Port] 수강 저장소 계약. 구현(Adapter) : infrastructure.persistence.EnrollmentRepositoryAdapter
 *  */
public interface EnrollmentRepository {

    /* 저장한 결과(DB 가 정한 id 가 들어 있다.)를 돌려준다. */
    Enrollment save(Enrollment enrollment);

    List<Enrollment> findByStudentId(Long studentId);

    Optional<Enrollment> findById(Long enrollmentId);
}
