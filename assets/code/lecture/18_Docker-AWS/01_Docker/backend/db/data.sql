-- 샘플 데이터. 실행할 때마다 추가되므로 한 번만 실행함
SET NAMES utf8mb4;   -- 한글이 깨지지 않게 함

INSERT INTO posts (title, content, author, created_at) VALUES
    ('게시판에 오신 것을 환영합니다', '이 글이 보이면 Next.js, Spring, MySQL이 모두 연결된 것입니다.', '강사', UTC_TIMESTAMP()),
    ('Docker로 실행 중', '내 컴퓨터에서 되던 앱이 서버에서도 똑같이 실행됩니다. 🐳', '강사', UTC_TIMESTAMP()),
    ('첫 글을 남겨 보세요', '글을 쓰고 새로고침해도 남아 있으면 DB에 저장된 것입니다.', '강사', UTC_TIMESTAMP());
