package com.wanted.lms.enrollment.infrastructure.persistence;

import com.wanted.lms.enrollment.domain.model.Enrollment;
import com.wanted.lms.enrollment.domain.repository.EnrollmentRepository;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/* 예시 코드 (수업 코드 아님) : JPA 대신 메모리에 저장하는 어댑터. 롤백되지 않고, 서버를 끄면 사라진다. */
@Repository
class InMemoryEnrollmentRepository implements EnrollmentRepository {

    private final Map<Long, Enrollment> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Enrollment save(Enrollment e) {
        Long id = e.getId() == null ? sequence.incrementAndGet() : e.getId();
        Enrollment saved = Enrollment.restore(id, e.getCourseId(), e.getStudentId(), e.getStatus(), e.getAppliedAt());
        store.put(id, saved);
        return saved;
    }

    @Override
    public List<Enrollment> findByStudentId(Long studentId) {
        return store.values().stream()
                .filter(e -> e.getStudentId().equals(studentId))
                .sorted(Comparator.comparing(Enrollment::getId).reversed())
                .toList();
    }

    @Override
    public Optional<Enrollment> findById(Long enrollmentId) {
        return Optional.ofNullable(store.get(enrollmentId));
    }
}
