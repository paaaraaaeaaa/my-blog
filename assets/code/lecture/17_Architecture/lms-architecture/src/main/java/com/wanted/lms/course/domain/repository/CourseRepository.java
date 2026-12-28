package com.wanted.lms.course.domain.repository;

import com.wanted.lms.course.domain.model.Course;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/* comment.
 *   [Port] 도메인이 저장소에 바라는 것만 적은 계약이다. 어떻게 저장하는지(JPA, MySQL)는 적지 않는다.
 *   구현(Adapter) : infrastructure.persistence.CourseRepositoryAdapter
 *   Application Service 는 이 인터페이스만 안다. 그래서 저장 기술이 바뀌어도 서비스와 도메인은 그대로다.
 *  */
public interface CourseRepository {

    List<Course> findAll();

    List<Course> findAllById(Collection<Long> courseIds);

    /* 정원 확인 : 같은 강좌에 신청이 동시에 몰려도 한 명씩 확인하도록 잠그고 읽는다. (어떻게 잠그는지는 어댑터가 정한다.) */
    Optional<Course> findByIdForUpdate(Long courseId);

    void save(Course course);
}
