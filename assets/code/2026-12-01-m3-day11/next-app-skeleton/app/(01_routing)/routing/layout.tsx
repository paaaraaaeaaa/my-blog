/*
    중첩 레이아웃 (Nested Layout) - app/(01_routing)/routing/layout.tsx

    폴더 안에 layout.tsx 를 만들면 해당 폴더와 "모든 하위 폴더"의 페이지에 적용된다.
    레이아웃은 바깥에서 안쪽으로 겹겹이 감싸진다.

        app/layout.tsx                              ->  Navbar + <main>{children}</main>
          app/(01_routing)/routing/layout.tsx       ->  챕터 제목 + 탭 메뉴 + {children}
            app/(01_routing)/routing/page.tsx       ->  실제 페이지 내용

    React 수업의 중첩 Route + Outlet 과 같은 역할을 "파일 위치"만으로 처리한다.
    탭을 이동해도 이 레이아웃은 유지되고 {children} 부분만 바뀐다.
*/
import Link from 'next/link';
import type { ReactNode } from 'react';

export default function RoutingLayout({ children }: { children: ReactNode }) {
    return (
        <>
            <h1>01. 라우팅 시스템</h1>

            {/* TODO 4: 하위 페이지로 이동하는 탭 메뉴를 Link 로 작성하자. 탭을 이동해도 이 영역은 그대로인 것을 확인하자. */}
            <nav className="tabs"></nav>

            {children}
        </>
    );
}
