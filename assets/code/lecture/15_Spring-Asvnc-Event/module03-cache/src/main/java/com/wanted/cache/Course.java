package com.wanted.cache;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tbl_course")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Course {

    public enum Status { DRAFT, OPEN, CLOSED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;
    private String title;
    private String instructor;
    private int price;
    private int capacity;
    private int enrolledCount;
    @Enumerated(EnumType.STRING)
    private Status status;

    /* 강좌 수정하기 -> 강좌 수정됨 */
    public void changePrice(int price) {
        this.price = price;
    }
}
