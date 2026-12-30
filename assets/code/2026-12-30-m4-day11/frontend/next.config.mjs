/** @type {import('next').NextConfig} */
const nextConfig = {

  // standalone 은 spring 에서 gradle 처럼 next.js app 을 bulid 하는 라이브러리이다.
  output: "standalone",
  // 로컬 개발용: /api 요청을 내 PC의 Spring으로 전달
  // AWS에서는 ALB가 /api 요청을 먼저 Spring으로 보내므로 사용되지 않음
  async rewrites() {
    return [{ source: "/api/:path*", destination: "http://localhost:8080/api/:path*" }];
  },
};

export default nextConfig;
