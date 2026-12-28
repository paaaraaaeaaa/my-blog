package com.wanted.lms.course.application.usecase;

/* [UseCase] 강좌의 자리를 잡고 돌려준다. 다른 컨텍스트에 여는 문이다. */
public interface CourseCommandUseCase {

    /* 정원이 찼으면 DomainRuleViolationException, 없는 강좌면 NoSuchElementException */
    void reserveSeat(Long courseId);

    void releaseSeat(Long courseId);
}
