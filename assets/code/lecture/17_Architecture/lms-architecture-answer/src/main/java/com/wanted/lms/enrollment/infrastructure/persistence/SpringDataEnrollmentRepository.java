package com.wanted.lms.enrollment.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/* Spring Data JPA. 어댑터 안에서만 쓴다. (package-private) */
interface SpringDataEnrollmentRepository extends JpaRepository<EnrollmentJpaEntity, Long> {

    List<EnrollmentJpaEntity> findByStudentIdOrderByIdDesc(Long studentId);
}
