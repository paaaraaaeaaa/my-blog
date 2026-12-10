/*
    네비게이션 바 (미리 만들어 둔 컴포넌트)

    _components 폴더
    폴더 이름 앞에 _ 를 붙이면 "프라이빗 폴더"가 되어 라우팅(URL)에서 제외된다.
    -> /_components 로 접속할 수 없다. 페이지가 아닌 컴포넌트를 모아두는 용도로 사용한다.

    'use client'
    usePathname 같은 훅(Hook)은 브라우저에서 동작하는 "클라이언트 컴포넌트"에서만 사용할 수 있다. (02 챕터)

    Link (next/link)
    React 수업의 react-router-dom Link / NavLink 와 같다. 새로고침 없이 페이지를 이동한다.
    NavLink 의 isActive 기능은 없으므로, usePathname() 으로 현재 주소를 직접 비교한다.
*/
'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';

type MenuItem = {
    href: string;
    label: string;
    match?: string;   // 이 경로로 시작하는 주소에서도 선택 표시 (ex. /fetching/pokemon/2)
};

type MenuGroup = {
    title: string;
    items: MenuItem[];
};

const menus: MenuGroup[] = [
    {
        title: '01. 라우팅',
        items: [
            { href: '/routing', label: 'App Router' },
            { href: '/routing/posts', label: '동적 라우트' },
            { href: '/routing/search', label: '검색 (searchParams)' },
        ],
    },
    {
        title: '02. 서버 / 클라이언트',
        items: [
            { href: '/rsc', label: '서버 컴포넌트' },
            { href: '/rsc/client', label: '클라이언트 컴포넌트' },
            { href: '/rsc/composition', label: '컴포넌트 조합' },
        ],
    },
    {
        title: '03. 데이터 페칭',
        items: [
            { href: '/fetching', label: '서버에서 fetch' },
            { href: '/fetching/csr', label: 'CSR (React 방식)' },
            { href: '/fetching/strategy', label: '렌더링 전략' },
            { href: '/fetching/streaming', label: '스트리밍 (Suspense)' },
            { href: '/fetching/pokemon/1', label: '포켓몬 도감', match: '/fetching/pokemon' },
        ],
    },
    {
        title: '04. Server Actions',
        items: [
            { href: '/actions', label: '할 일 목록' },
            { href: '/actions/form', label: '회원가입 폼' },
        ],
    },
];

export default function Navbar() {
    // 현재 주소 (ex. /routing/posts/1)
    // 반환 타입이 string | null 이므로 null 이면 빈 문자열을 사용한다. (TS 03 챕터 - null 유니온)
    const pathname = usePathname() ?? '';

    // 현재 주소와 가장 길게 일치하는 메뉴 하나만 선택 표시한다.
    // ex) /routing/posts/1  ->  '/routing' 이 아닌 '/routing/posts' 메뉴가 선택된다.
    const activeHref = menus
        .flatMap((menu) => menu.items)
        .map((item) => ({ href: item.href, base: item.match ?? item.href }))
        .filter(({ base }) => pathname === base || pathname.startsWith(`${base}/`))
        .sort((a, b) => b.base.length - a.base.length)[0]?.href;

    const isActive = (href: string) => href === activeHref;

    return (
        <nav className="nav">
            <h2>
                <Link href="/">Next.js 챕터</Link>
            </h2>

            {menus.map((menu) => (
                <div key={menu.title} style={{ display: 'flex', flexDirection: 'column' }}>
                    <h4>{menu.title}</h4>
                    {menu.items.map((item) => (
                        <Link key={item.href} href={item.href} className={isActive(item.href) ? 'active' : undefined}>
                            {item.label}
                        </Link>
                    ))}
                </div>
            ))}
        </nav>
    );
}
