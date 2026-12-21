package com.wanted.cache;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    /* 수강 가능 강좌 : 공개(OPEN)되어 있고 정원이 남은 강좌 */
    @Query("select c from Course c where c.status = 'OPEN' and c.enrolledCount < c.capacity")
    List<Course> findAvailableCourses();
}
