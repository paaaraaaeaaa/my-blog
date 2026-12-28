-- =====================================================================
-- Clean Architecture 수업용 DB Script
-- - 스키마 : menudb (계정 wanted / wanted)
-- - 지난 수업의 tbl_course, tbl_enrollment 와 겹치지 않게 arch_ 로 시작하는 테이블을 따로 쓴다.
-- - 테이블마다 주인 컨텍스트가 있다. 다른 컨텍스트의 테이블은 읽지도 쓰지도 않는다. (컨텍스트 사이에는 FK 도 걸지 않는다.)
--     [강좌]      arch_course
--     [수강 관리] arch_enrollment
--     [결제]      arch_payment (2일차에 쓴다.)
-- - 실습을 처음부터 다시 하고 싶으면 이 스크립트를 다시 실행한다.
-- =====================================================================

use menudb;

-- 1. 테이블 삭제
DROP TABLE IF EXISTS arch_payment;
DROP TABLE IF EXISTS arch_enrollment;
DROP TABLE IF EXISTS arch_course;

-- 2. 테이블 생성
-- [강좌] 강좌 개설하기 API 는 만들지 않는다. 아래 INSERT 로 넣어 둔다.
CREATE TABLE arch_course
(
    course_id      BIGINT AUTO_INCREMENT COMMENT '강좌번호',
    title          VARCHAR(100) NOT NULL COMMENT '강좌명',
    price          INT          NOT NULL COMMENT '수강료',
    capacity       INT          NOT NULL COMMENT '정원',
    enrolled_count INT          NOT NULL DEFAULT 0 COMMENT '신청인원 (신청 + 승인)',
    CONSTRAINT pk_arch_course PRIMARY KEY (course_id)
) ENGINE = INNODB COMMENT '[강좌] 강좌';

-- [수강 관리] 수강
--   course_id, student_id : 다른 컨텍스트의 것이라 ID 만 가진다. (FK 도, 이름 같은 개인정보도 두지 않는다.)
CREATE TABLE arch_enrollment
(
    enrollment_id BIGINT AUTO_INCREMENT COMMENT '수강번호',
    course_id     BIGINT      NOT NULL COMMENT '강좌번호 (강좌)',
    student_id    BIGINT      NOT NULL COMMENT '수강생번호',
    status        VARCHAR(10) NOT NULL COMMENT '수강상태 (APPLIED:신청, APPROVED:승인, REJECTED:거부)',
    applied_at    DATETIME(6) NOT NULL COMMENT '신청일시',
    CONSTRAINT pk_arch_enrollment PRIMARY KEY (enrollment_id)
) ENGINE = INNODB COMMENT '[수강 관리] 수강';

-- [결제] 결제 (2일차)
--   enrollment_id : 수강 관리 컨텍스트의 ID 를 값으로만 가진다. 다른 컨텍스트라서 FK 를 걸지 않는다. (나중에 DB 를 나눌 수 있다.)
--   uk_arch_payment_enrollment : 수강 한 건에 결제는 한 번. 결제 버튼을 두 번 눌러도 두 번 결제되지 않는다.
CREATE TABLE arch_payment
(
    payment_id     BIGINT AUTO_INCREMENT COMMENT '결제번호',
    enrollment_id  BIGINT       NOT NULL COMMENT '수강번호 (수강 관리)',
    amount         INT          NOT NULL COMMENT '결제금액',
    status         VARCHAR(10)  NOT NULL COMMENT '결제상태 (STARTED:결제 중, COMPLETED:완료, FAILED:실패)',
    failure_reason VARCHAR(100) NULL COMMENT '실패사유',
    started_at     DATETIME(6)  NOT NULL COMMENT '결제시작일시',
    CONSTRAINT pk_arch_payment PRIMARY KEY (payment_id),
    CONSTRAINT uk_arch_payment_enrollment UNIQUE (enrollment_id)
) ENGINE = INNODB COMMENT '[결제] 결제';

-- 3. 강좌
INSERT INTO arch_course (title, price, capacity) VALUES ('Spring 핵심 원리', 50000, 30);
INSERT INTO arch_course (title, price, capacity) VALUES ('JPA 실전', 70000, 2);                -- 정원 확인 : 세 번째 신청은 막힌다.
INSERT INTO arch_course (title, price, capacity) VALUES ('Clean Architecture', 90000, 30);
INSERT INTO arch_course (title, price, capacity) VALUES ('AI 엔지니어 부트캠프', 1500000, 30);  -- 2일차 : 결제 시스템 한도(100만 원)를 넘어 결제 실패됨 → 수강 거부됨

COMMIT;
