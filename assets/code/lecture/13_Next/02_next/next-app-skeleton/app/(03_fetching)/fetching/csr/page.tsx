/*
    CSR (Client Side Rendering) - React 수업 방식 그대로

    /fetching 과 같은 화면을 React 수업(06_fetch.jsx) 방식으로 만든 것이다. 두 페이지를 비교해보자.
    - 'use client' + useState + useEffect 로 "브라우저에서" 데이터를 요청한다.
    - 서버가 보내는 HTML 에는 "불러오는 중..." 만 들어 있고, 회원 정보는 없다. (페이지 소스 보기로 확인)
    - 브라우저에서 JS 가 실행된 후에야 API 를 요청하므로 데이터가 늦게 보인다.

    TS 로 바뀐 부분
    useState([]) 만 쓰면 TS 는 never[] (아무것도 넣을 수 없는 배열)로 추론한다.
    -> useState<User[]>([]) 처럼 제네릭으로 타입을 알려준다. (TS 04 챕터)

    CSR 은 언제 쓸까?
    로그인한 사용자만 보는 화면, 실시간으로 자주 바뀌는 데이터, 검색엔진 노출이 필요 없는 관리자 화면 등
*/
'use client';

import { useEffect, useState } from 'react';
import type { User } from '@/lib/users';
import UserCard from '../_components/UserCard';

export default function CsrPage() {
    // TODO 1: useState 에 제네릭으로 User[] 타입을 지정하자. (지정하지 않으면 아래 setUsers(json) 에 빨간 줄이 생긴다)
    const [users, setUsers] = useState([]);

    // 마운트 시 한 번만 회원 목록을 요청한다. (React 수업과 같은 코드이므로 미리 제공)
    useEffect(() => {
        async function loadUsers() {
            const res = await fetch('https://jsonplaceholder.typicode.com/users');
            const json: User[] = await res.json();
            setUsers(json);
        }
        loadUsers();
    }, []);

    if (users.length === 0) return <h3>불러오는 중... (useEffect 방식)</h3>;

    return (
        <>
            <h1>03. CSR - 브라우저에서 데이터 가져오기</h1>
            <p>개발자 도구 Network 탭에서 브라우저가 직접 jsonplaceholder 에 요청하는 것을 확인하자.</p>
            <div>
                {users.map((user) => (
                    <UserCard key={user.id} user={user} />
                ))}
            </div>
        </>
    );
}
