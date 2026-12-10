/*
    루트 레이아웃 (Root Layout) - app/layout.tsx

    React(Vite) 프로젝트와 비교
    - index.html           -> 이 파일의 <html>, <body> 가 대신한다. (index.html 파일이 없다.)
    - main.jsx (createRoot) -> Next.js 가 알아서 처리한다.
    - App.jsx (BrowserRouter, Routes, Route) -> 폴더 구조가 곧 라우팅이다. (01 챕터)
    - Layout.jsx (<Outlet/>) -> 이 파일의 {children} 이 Outlet 역할을 한다.

    규칙
    1. app 폴더 최상위에 반드시 하나 있어야 한다.
    2. <html> 과 <body> 태그를 직접 작성해야 한다.
    3. 페이지를 이동해도 레이아웃은 다시 렌더링되지 않는다. (Navbar 는 그대로, children 만 교체)

    metadata
    <head> 안의 <title>, <meta> 를 객체로 작성하면 Next.js 가 만들어준다.
*/
import type { Metadata } from 'next';
import type { ReactNode } from 'react';
import Navbar from './_components/Navbar';
import './globals.css';

export const metadata: Metadata = {
    title: 'Next.js 챕터',
    description: 'TypeScript + Next.js 수업 예제',
};

// children 의 타입 : 화면에 그릴 수 있는 모든 것(JSX, 문자열, 숫자, null 등) = ReactNode
export default function RootLayout({ children }: { children: ReactNode }) {
    return (
        <html lang="ko">
            <body>
                <div className="layout">
                    <Navbar />
                    <main className="content">{children}</main>
                </div>
            </body>
        </html>
    );
}
