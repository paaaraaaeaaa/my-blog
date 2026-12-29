import type { ReactNode } from "react";
import Link from "next/link";
import { CURRENT_STUDENT_ID } from "@/shared/config";
import { QueryProvider } from "./query-provider";
import "../styles/globals.css";

// [_app/layout] 모든 화면을 감싸는 틀 : 전역 스타일, Provider, 상단 메뉴
// app/layout.tsx(Next 의 라우트 파일)는 이것을 다시 내보내기만 한다.
export function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="ko">
      <body className="bg-gray-50 text-gray-900">
        <QueryProvider>
          <nav className="border-b border-gray-200 bg-white">
            <div className="mx-auto flex max-w-3xl items-center gap-6 px-4 py-3">
              <span className="font-bold">LMS</span>
              <Link href="/courses" className="text-sm hover:text-blue-600">
                강좌 목록
              </Link>
              <Link href="/my/enrollments" className="text-sm hover:text-blue-600">
                내 수강
              </Link>
              <span className="ml-auto text-xs text-gray-500">수강생 {CURRENT_STUDENT_ID} (로그인 흉내)</span>
            </div>
          </nav>
          <main className="mx-auto max-w-3xl px-4 py-8">{children}</main>
        </QueryProvider>
      </body>
    </html>
  );
}
