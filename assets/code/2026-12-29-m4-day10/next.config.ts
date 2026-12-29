import type { NextConfig } from "next";

// 백엔드 수업의 프로젝트(backend/lms-architecture)가 8080 에서 돈다.
const LMS_API_URL = process.env.LMS_API_URL ?? "http://localhost:8080";

const nextConfig: NextConfig = {
  cacheComponents: true,
  partialPrefetching: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  // 브라우저는 같은 주소(localhost:3000)의 /api/** 로 부른다. Next 서버가 백엔드로 넘겨 준다. (CORS 설정이 필요 없다.)
  //   /api/courses -> http://localhost:8080/courses
  // 첫 화면(/)은 강좌 목록으로 보낸다.
  async redirects() {
    return [{ source: "/", destination: "/courses", permanent: false }];
  },
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${LMS_API_URL}/:path*` }];
  },
};

export default nextConfig;
