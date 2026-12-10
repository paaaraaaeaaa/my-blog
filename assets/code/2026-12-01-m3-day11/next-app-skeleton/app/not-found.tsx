/*
    not-found.tsx - 404 페이지
    1. 존재하지 않는 주소로 접속했을 때
    2. 페이지에서 notFound() 를 호출했을 때
    이 화면이 보인다. (React 수업의 <Route path="*" element={<Error404/>}/> 역할)
*/
import Link from 'next/link';

export default function NotFound() {
    return (
        <>
            <h1>404 NOT FOUND</h1>
            <h3>준비가 안 된 페이지 입니다.</h3>
            <Link href="/">메인으로</Link>
        </>
    );
}
