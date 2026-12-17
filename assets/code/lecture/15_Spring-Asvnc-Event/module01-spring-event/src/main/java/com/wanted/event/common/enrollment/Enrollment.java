package com.wanted.event.common.enrollment;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/* 수강 관리 컨텍스트의 수강 */
@Entity
@Table(name = "tbl_enrollment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Enrollment {

    public enum Status { APPLIED, APPROVED, REJECTED, CANCELED }

    @Id
    private Long enrollmentId;
    private String studentName;
    @Enumerated(EnumType.STRING)
    private Status status;

    public void approve() {
        this.status = Status.APPROVED;
    }
}
