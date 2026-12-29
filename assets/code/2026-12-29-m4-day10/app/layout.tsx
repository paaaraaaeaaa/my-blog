import type { Metadata } from "next";

// [Next 라우트 파일] app/ 폴더는 주소(URL)만 정한다. 화면 코드는 src/ 의 FSD 레이어에 있다.
export const metadata: Metadata = {
  title: "LMS - FSD",
  description: "이벤트 스토밍 보드로 만든 LMS 화면 (Feature-Sliced Design)",
};

export { RootLayout as default } from "@/_app/layout";
