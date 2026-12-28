package com.wanted.lms.course.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

/* Spring Data JPA. 어댑터 안에서만 쓴다. (package-private) */
interface SpringDataCourseRepository extends JpaRepository<CourseJpaEntity, Long> {

    /* SELECT ... FOR UPDATE : 트랜잭션이 끝날 때까지 다른 신청은 이 강좌 행을 기다린다. (동시 신청에도 정원을 넘지 않는다.) */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CourseJpaEntity> findForUpdateById(Long id);
}
