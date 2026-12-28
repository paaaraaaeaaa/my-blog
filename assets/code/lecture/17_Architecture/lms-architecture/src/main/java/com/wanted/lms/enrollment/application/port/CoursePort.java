package com.wanted.lms.enrollment.application.port;

import java.util.Collection;
import java.util.List;

/* comment.
 *   [Port (나가는 쪽)] 수강이 강좌에게 바라는 것. 수강에 필요한 만큼만 적는다.
 *   구현(Adapter) : infrastructure.adapter.CourseAdapter
 *  */
public interface CoursePort {

    /* 정원 확인 : 자리를 하나 잡는다. 정원이 찼으면 DomainRuleViolationException */
    void reserveSeat(Long courseId);

    /* 잡아 둔 자리를 돌려준다. */
    void releaseSeat(Long courseId);

    List<CourseInfo> findCourses(Collection<Long> courseIds);
}
