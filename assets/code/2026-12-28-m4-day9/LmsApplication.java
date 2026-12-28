package com.wanted.lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/* comment.
 *   LMS - Clean Architecture. 이벤트 스토밍 보드의 컨텍스트가 패키지가 된다.
 *
 *     course     : 강좌. 정원을 지킨다.
 *     enrollment : 수강 관리. 신청 -> 승인 / 거부
 *     payment    : 결제
 *     global     : 공통 도구
 *
 *   컨텍스트마다 4계층으로 나눈다. 의존은 안쪽(domain)으로만 향한다.
 *     presentation -> application -> domain <- infrastructure
 *
 *   컨텍스트끼리는 이렇게 만난다. (확인 : ArchitectureTest)
 *     수강 -> 강좌 : CoursePort     -> CourseAdapter     -> 강좌의 UseCase
 *     결제 -> 수강 : EnrollmentPort -> EnrollmentAdapter -> 수강의 UseCase
 *     결제 => 수강 : 결제 완료됨 / 결제 실패됨 이벤트 -> PaymentResultListener
 *
 *   1일차 TODO 1 ~ 6 (http/enrollment.http), 2일차 TODO 7 ~ 14 (http/payment.http)
 *   실행 전 sql/lms-architecture-script.sql 을 실행한다.
 *  */
@SpringBootApplication
public class LmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LmsApplication.class, args);
    }
}
