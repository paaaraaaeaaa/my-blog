package com.wanted.lms.enrollment.infrastructure.persistence;

import com.wanted.lms.enrollment.domain.model.EnrollmentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/* comment.
 *   [저장 모델] 테이블 arch_enrollment 에 맞춘 JPA 엔티티.
 *   바깥(infrastructure)이 안쪽(domain)의 EnrollmentStatus 를 아는 것은 괜찮다. 의존은 안쪽으로 향한다.
 *  */
@Entity
@Table(name = "arch_enrollment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class EnrollmentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "enrollment_id")
    private Long id;

    private Long courseId;
    private Long studentId;

    @Enumerated(EnumType.STRING)
    private EnrollmentStatus status;

    private Instant appliedAt;

    EnrollmentJpaEntity(Long courseId, Long studentId, EnrollmentStatus status, Instant appliedAt) {
        this.courseId = courseId;
        this.studentId = studentId;
        this.status = status;
        this.appliedAt = appliedAt;
    }

    void changeStatus(EnrollmentStatus status) {
        this.status = status;
    }
}
