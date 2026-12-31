/** @type {import('next').NextConfig} */
const nextConfig = {
  // Dockerfile에서 실행에 필요한 파일만 복사하기 위한 설정
  output: "standalone",

  // 로컬 개발용: /api 요청을 내 PC의 Spring으로 전달
  // AWS에서는 ALB가 /api 요청을 먼저 Spring으로 보내므로 사용되지 않음
  async rewrites() {
    return [{ source: "/api/:path*", destination: "http://localhost:8080/api/:path*" }];
  },
};

export default nextConfig;
