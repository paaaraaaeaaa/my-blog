package com.wanted.lms.course.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/* comment.
 *   [저장 모델] 테이블 arch_course 에 맞춘 JPA 엔티티. 규칙은 없다. 규칙은 도메인 모델 Course 가 가진다.
 *   도메인 모델과 나눈 까닭 : 테이블 구조가 바뀌어도 도메인 모델은 그대로 두고, 어댑터의 변환만 고친다.
 *  */
@Entity
@Table(name = "arch_course")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class CourseJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Long id;

    private String title;
    private int price;
    private int capacity;
    private int enrolledCount;

    void changeEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }
}
