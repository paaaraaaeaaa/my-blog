package com.wanted.lms.course;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    /* 수강 신청할 때는 강좌 행을 잠그고 읽는다. (SELECT ... FOR UPDATE)
       잠그지 않으면 같은 강좌에 동시에 신청한 트랜잭션끼리 서로를 기다리다 데드락(500)이 나고, 신청 인원도 덜 세어진다.
       (k6 로 동시 사용자를 늘리면 보인다. docs/k6.md) */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Course> findForUpdateByCourseId(Long courseId);
}
