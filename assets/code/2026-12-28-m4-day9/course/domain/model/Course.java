package com.wanted.lms.course.domain.model;

import com.wanted.lms.global.domain.DomainRuleViolationException;

/* comment.
 *   강좌 애그리거트. 정원을 넘겨 자리를 내주지 않는다.
 *   Spring, JPA 를 모르는 순수 Java 클래스다. 저장은 infrastructure 의 CourseJpaEntity 가 맡는다.
 *  */
public class Course {

    private final Long id;
    private final String title;
    private final int price;
    private final int capacity;
    private int enrolledCount;

    private Course(Long id, String title, int price, int capacity, int enrolledCount) {
        this.id = id;
        this.title = title;
        this.price = price;
        this.capacity = capacity;
        this.enrolledCount = enrolledCount;
    }

    /* 저장해 둔 값으로 되살린다. (어댑터가 DB 에서 읽은 뒤 부른다.) */
    public static Course restore(Long id, String title, int price, int capacity, int enrolledCount) {
        return new Course(id, title, price, capacity, enrolledCount);
    }

    /* [보드 5단계] 정책 '정원 확인' */
    public void reserveSeat() {
        if (enrolledCount >= capacity) {
            throw new DomainRuleViolationException("정원이 찼습니다. (정원 " + capacity + "명)");
        }
        enrolledCount++;
    }

    /* 잡아 둔 자리를 돌려준다. */
    public void releaseSeat() {
        if (enrolledCount == 0) {
            throw new DomainRuleViolationException("돌려줄 자리가 없습니다.");
        }
        enrolledCount--;
    }

    public int remainingSeats() {
        return capacity - enrolledCount;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getPrice() {
        return price;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }
}
