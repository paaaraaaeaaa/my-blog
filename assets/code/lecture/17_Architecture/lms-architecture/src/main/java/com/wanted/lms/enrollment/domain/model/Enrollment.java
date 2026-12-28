package com.wanted.lms.enrollment.domain.model;

import com.wanted.lms.global.domain.DomainRuleViolationException;

import java.time.Instant;

/* comment.
 *   [보드 9단계] 수강 애그리거트의 루트(AR). 수강 상태는 이 클래스의 메서드로만 바뀐다.
 *   수강생은 ID 만 가진다. 수강생이 누구인지(이름, 이메일)는 계정/권한 컨텍스트가 안다. (로그와 DB 에 개인정보를 두지 않는다.)
 *
 *   시각(Instant)은 밖에서 받는다. 도메인이 Instant.now() 를 직접 부르지 않아야 테스트에서 시각을 고정할 수 있다.
 *   (현재 시각은 Application Service 가 Clock 으로 구해 넘긴다.)
 *  */
public class Enrollment {

    private final Long id;
    private final Long courseId;
    private final Long studentId;
    private EnrollmentStatus status;
    private final Instant appliedAt;

    private Enrollment(Long id, Long courseId, Long studentId, EnrollmentStatus status, Instant appliedAt) {
        if (courseId == null || studentId == null) {
            throw new DomainRuleViolationException("강좌와 수강생이 있어야 수강을 신청할 수 있습니다.");
        }
        this.id = id;
        this.courseId = courseId;
        this.studentId = studentId;
        this.status = status;
        this.appliedAt = appliedAt;
    }

    /* [보드] 수강생 : 수강 신청하기 -> 수강 신청됨. id 는 저장할 때 DB 가 정한다. */
    public static Enrollment apply(Long courseId, Long studentId, Instant appliedAt) {
        return new Enrollment(null, courseId, studentId, EnrollmentStatus.APPLIED, appliedAt);
    }

    /* 저장해 둔 값으로 되살린다. (어댑터가 DB 에서 읽은 뒤 부른다.) */
    public static Enrollment restore(Long id, Long courseId, Long studentId, EnrollmentStatus status, Instant appliedAt) {
        return new Enrollment(id, courseId, studentId, status, appliedAt);
    }

    /* [2일차] [보드] 시스템 : 수강 승인하기 -> 수강 승인됨 (결제 완료됨에 반응한다.) */
    public void approve() {
        ensureApplied();
        this.status = EnrollmentStatus.APPROVED;
    }

    /* [2일차] [보드] 시스템 : 수강 거부하기 -> 수강 거부됨 (결제 실패됨에 반응한다.) */
    public void reject() {
        ensureApplied();
        this.status = EnrollmentStatus.REJECTED;
    }

    /* 신청 상태일 때만 승인 · 거부할 수 있다. 같은 결제 이벤트가 두 번 와도 두 번 바뀌지 않는다. */
    private void ensureApplied() {
        if (status != EnrollmentStatus.APPLIED) {
            throw new DomainRuleViolationException("신청 상태의 수강만 승인 · 거부할 수 있습니다. (지금 : " + status.label() + ")");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getCourseId() {
        return courseId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }
}
