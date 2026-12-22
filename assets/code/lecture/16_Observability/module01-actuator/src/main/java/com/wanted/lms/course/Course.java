package com.wanted.lms.course;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tbl_course")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Course {

    @Id
    private Long courseId;
    private String title;
    private int price;
    private int capacity;
    private int enrolledCount;

    /* 정책 : 정원 확인 */
    public void reserveSeat() {
        if (enrolledCount >= capacity) {
            throw new IllegalStateException("정원이 가득 찼습니다. capacity=" + capacity);
        }
        enrolledCount++;
    }
}
