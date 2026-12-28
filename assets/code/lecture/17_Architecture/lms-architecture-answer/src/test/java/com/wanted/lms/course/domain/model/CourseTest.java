package com.wanted.lms.course.domain.model;

import com.wanted.lms.global.domain.DomainRuleViolationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/* comment.
 *   도메인 테스트 : Spring 도, DB 도 없다. new 로 만들고 메서드를 부른다. (1초도 안 걸린다.)
 *   도메인이 바깥을 모르기 때문에 가능하다. TODO 1 을 쓰면 초록이 된다.
 *  */
class CourseTest {

    @Test
    void 자리가_있으면_신청_인원이_는다() {
        Course course = Course.restore(1L, "JPA 실전", 70000, 2, 1);

        course.reserveSeat();

        assertThat(course.getEnrolledCount()).isEqualTo(2);
        assertThat(course.remainingSeats()).isZero();
    }

    @Test
    void 정원이_찼으면_막는다() {
        Course course = Course.restore(1L, "JPA 실전", 70000, 2, 2);

        assertThatThrownBy(course::reserveSeat)
                .isInstanceOf(DomainRuleViolationException.class)
                .hasMessageContaining("정원");
        assertThat(course.getEnrolledCount()).isEqualTo(2);
    }

    @Test
    void 자리를_돌려주면_남은_자리가_는다() {
        Course course = Course.restore(1L, "JPA 실전", 70000, 2, 2);

        course.releaseSeat();

        assertThat(course.remainingSeats()).isEqualTo(1);
    }
}
