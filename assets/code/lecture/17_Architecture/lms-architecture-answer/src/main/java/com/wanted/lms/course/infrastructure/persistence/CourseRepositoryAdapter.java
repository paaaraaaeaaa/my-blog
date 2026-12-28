package com.wanted.lms.course.infrastructure.persistence;

import com.wanted.lms.course.domain.model.Course;
import com.wanted.lms.course.domain.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/* comment.
 *   [Adapter] 도메인의 Port(CourseRepository)를 JPA 로 구현한다. 하는 일은 변환뿐이다. (규칙을 판단하지 않는다.)
 *     읽을 때 : CourseJpaEntity -> Course (toDomain)
 *     쓸 때   : Course 의 바뀐 값(신청 인원) -> CourseJpaEntity
 *  */
@Repository
@RequiredArgsConstructor
class CourseRepositoryAdapter implements CourseRepository {

    private final SpringDataCourseRepository repository;

    @Override
    public List<Course> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Course> findAllById(Collection<Long> courseIds) {
        return repository.findAllById(courseIds).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Course> findByIdForUpdate(Long courseId) {
        return repository.findForUpdateById(courseId).map(this::toDomain);
    }

    @Override
    public void save(Course course) {
        // 같은 트랜잭션에서 이미 읽은 엔티티라 값만 바꾸면 커밋할 때 UPDATE 된다. (변경 감지)
        repository.findById(course.getId()).orElseThrow().changeEnrolledCount(course.getEnrolledCount());
    }

    private Course toDomain(CourseJpaEntity entity) {
        return Course.restore(entity.getId(), entity.getTitle(), entity.getPrice(), entity.getCapacity(), entity.getEnrolledCount());
    }
}
