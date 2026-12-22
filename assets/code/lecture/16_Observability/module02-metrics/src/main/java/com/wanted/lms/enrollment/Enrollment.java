package com.wanted.lms.enrollment;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tbl_enrollment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Enrollment {

    public enum Status { APPLIED, APPROVED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long enrollmentId;
    private Long courseId;
    private String studentName;
    @Enumerated(EnumType.STRING)
    private Status status = Status.APPLIED;
    private LocalDateTime appliedAt = LocalDateTime.now();

    /* 수강 신청하기 -> 수강 신청됨 */
    public Enrollment(Long courseId, String studentName) {
        this.courseId = courseId;
        this.studentName = studentName;
    }

    /* 결제 완료됨 -> 수강 승인됨 */
    public void approve() {
        this.status = Status.APPROVED;
    }
}
