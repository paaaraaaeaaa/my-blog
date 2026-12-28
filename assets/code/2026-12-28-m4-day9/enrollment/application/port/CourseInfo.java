package com.wanted.lms.enrollment.application.port;

/* 수강이 강좌에 대해 알아야 하는 것. 정원과 남은 자리는 강좌의 일이라 없다. */
public record CourseInfo(Long courseId, String title, int price) {
}
