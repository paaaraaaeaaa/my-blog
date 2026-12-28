package com.wanted.lms.enrollment.infrastructure.persistence;

import com.wanted.lms.enrollment.domain.model.Enrollment;
import com.wanted.lms.enrollment.domain.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/* comment.
 *   [Adapter] 도메인의 Port(EnrollmentRepository)를 JPA 로 구현한다.
 *   도메인 모델(Enrollment)과 저장 모델(EnrollmentJpaEntity)을 서로 바꾸는 곳은 여기 하나뿐이다.
 *  */
@Repository
@RequiredArgsConstructor
class EnrollmentRepositoryAdapter implements EnrollmentRepository {

    private final SpringDataEnrollmentRepository repository;

    @Override
    public Enrollment save(Enrollment enrollment) {
        EnrollmentJpaEntity entity = enrollment.getId() == null
                ? new EnrollmentJpaEntity(enrollment.getCourseId(), enrollment.getStudentId(), enrollment.getStatus(), enrollment.getAppliedAt())
                : repository.findById(enrollment.getId()).orElseThrow();
        entity.changeStatus(enrollment.getStatus());
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Enrollment> findByStudentId(Long studentId) {
        return repository.findByStudentIdOrderByIdDesc(studentId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Enrollment> findById(Long enrollmentId) {
        return repository.findById(enrollmentId).map(this::toDomain);
    }

    /* 저장 모델 -> 도메인 모델. 위쪽 계층(application)에는 JPA 엔티티가 새어 나가지 않는다. */
    private Enrollment toDomain(EnrollmentJpaEntity entity) {
        return Enrollment.restore(entity.getId(), entity.getCourseId(), entity.getStudentId(), entity.getStatus(), entity.getAppliedAt());
    }
}
