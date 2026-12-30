-- 테이블을 만드는 스크립트. 여러 번 실행해도 안전함
CREATE TABLE IF NOT EXISTS posts (
    id         BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(100)  NOT NULL,
    content    VARCHAR(2000) NOT NULL,
    author     VARCHAR(30)   NOT NULL,
    image_name VARCHAR(50)   NULL,      -- 이미지 파일의 이름. 파일 자체는 S3에 저장
    created_at DATETIME      NOT NULL
) DEFAULT CHARSET = utf8mb4;
