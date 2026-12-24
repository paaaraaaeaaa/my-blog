-- =====================================================================
-- Spring Actuator · 관측 수업용 DB Script
-- - 스키마 : menudb (계정 wanted / wanted)
-- - 테이블은 지난 수업(Spring Event / Async / Cache)과 같다. (이번 수업은 핵심 흐름만 쓰므로 상태 값이 줄었다.)
--     강좌(tbl_course) - 수강(tbl_enrollment) - 결제(tbl_course_payment)
-- - 지난 수업 데이터(1 ~ 5번 강좌, 수강 7건)에 부하 테스트(k6)용 강좌(6 ~ 10번)를 더했다.
-- - menudb 의 기존 테이블(tbl_menu, tbl_payment 등)은 건드리지 않는다.
-- - 부하 테스트를 할 때마다 이 스크립트를 다시 실행해 초기화한다.
--   (앞 테스트가 남긴 수강·결제 데이터가 다음 테스트의 결과를 바꾼다.)
-- =====================================================================

-- 1. 테이블 삭제
DROP TABLE IF EXISTS tbl_course_payment;
DROP TABLE IF EXISTS tbl_enrollment;
DROP TABLE IF EXISTS tbl_course;

-- 2. 테이블 생성
CREATE TABLE tbl_course
(
    course_id      BIGINT AUTO_INCREMENT COMMENT '강좌번호',
    title          VARCHAR(100) NOT NULL COMMENT '강좌명',
    instructor     VARCHAR(30)  NOT NULL COMMENT '강사',
    price          INT          NOT NULL COMMENT '수강료',
    capacity       INT          NOT NULL COMMENT '정원',
    enrolled_count INT          NOT NULL DEFAULT 0 COMMENT '신청인원',
    status         VARCHAR(10)  NOT NULL COMMENT '강좌상태(DRAFT:작성중, OPEN:공개, CLOSED:폐강)',
    CONSTRAINT pk_course_id PRIMARY KEY (course_id)
) ENGINE = INNODB COMMENT '강좌';

CREATE TABLE tbl_enrollment
(
    enrollment_id BIGINT AUTO_INCREMENT COMMENT '수강번호',
    course_id     BIGINT      NOT NULL COMMENT '강좌번호',
    student_name  VARCHAR(30) NOT NULL COMMENT '수강생',
    status        VARCHAR(10) NOT NULL COMMENT '수강상태(APPLIED:신청, APPROVED:승인)',
    applied_at    DATETIME    NOT NULL COMMENT '신청일시',
    CONSTRAINT pk_enrollment_id PRIMARY KEY (enrollment_id),
    CONSTRAINT fk_enrollment_course_id FOREIGN KEY (course_id) REFERENCES tbl_course (course_id)
) ENGINE = INNODB COMMENT '수강';

CREATE TABLE tbl_course_payment
(
    payment_id    BIGINT AUTO_INCREMENT COMMENT '결제번호',
    enrollment_id BIGINT      NOT NULL COMMENT '수강번호',
    amount        INT         NOT NULL COMMENT '결제금액',
    status        VARCHAR(10) NOT NULL COMMENT '결제상태(REQUESTED:시작, COMPLETED:완료, FAILED:실패)',
    requested_at  DATETIME    NOT NULL COMMENT '결제요청일시',
    CONSTRAINT pk_payment_id PRIMARY KEY (payment_id),
    CONSTRAINT fk_payment_enrollment_id FOREIGN KEY (enrollment_id) REFERENCES tbl_enrollment (enrollment_id)
) ENGINE = INNODB COMMENT '강좌결제';

-- 3. 데이터 삽입
INSERT INTO tbl_course (title, instructor, price, capacity, enrolled_count, status)
VALUES ('자바 기초', '김자바', 100000, 30, 3, 'OPEN'),
       ('스프링 핵심 원리', '이스프', 150000, 20, 2, 'OPEN'),
       ('JPA 실전', '박영속', 120000, 2, 2, 'OPEN'),      -- 정원이 가득 찬 강좌
       ('리액트 입문', '최리액', 90000, 25, 0, 'DRAFT'),  -- 아직 공개 전인 강좌
       ('도커와 쿠버네티스', '정도커', 200000, 15, 0, 'CLOSED'), -- 폐강된 강좌
       -- 부하 테스트(k6)용 : 정원이 큰 온라인 강좌. k6 는 6 ~ 10번 강좌에 신청한다.
       ('자바 기초 (온라인)', '김자바', 50000, 100000, 0, 'OPEN'),
       ('스프링 부트 입문 (온라인)', '이스프', 70000, 100000, 0, 'OPEN'),
       ('SQL 첫걸음 (온라인)', '박쿼리', 40000, 100000, 0, 'OPEN'),
       ('Git 과 협업 (온라인)', '최깃', 30000, 100000, 0, 'OPEN'),
       ('알고리즘 기초 (온라인)', '정알고', 60000, 100000, 0, 'OPEN');

INSERT INTO tbl_enrollment (course_id, student_name, status, applied_at)
VALUES (1, '홍길동', 'APPLIED', NOW()),
       (1, '유관순', 'APPLIED', NOW()),
       (1, '이순신', 'APPLIED', NOW()),
       (2, '강감찬', 'APPLIED', NOW()),
       (2, '신사임당', 'APPLIED', NOW()),
       (3, '장영실', 'APPROVED', NOW()),
       (3, '세종대왕', 'APPROVED', NOW());

COMMIT;
