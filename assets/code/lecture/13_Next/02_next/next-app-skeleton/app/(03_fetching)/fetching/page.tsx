/*
    03. 데이터 페칭 - 서버 컴포넌트에서 fetch

    React 수업(06_fetch.jsx)의 방식
        const [users, setUsers] = useState([]);
        useEffect(() => {
            async function loadUsers() { ... setUsers(json); }
            loadUsers();
        }, []);
        if (users.length === 0) return <h3>불러오는 중...</h3>;

    Next.js 서버 컴포넌트의 방식
        export default async function Page() {
            const res = await fetch(url);
            const users: User[] = await res.json();
            return ...
        }
    -> 컴포넌트를 async 로 만들고 await 로 데이터를 받으면 끝이다.
       useState, useEffect, 의존성 배열, 로딩 state 가 모두 필요 없다.

    장점
    1. 데이터가 채워진 HTML 이 브라우저에 도착한다. (페이지 소스 보기로 확인 -> SEO 에 유리)
    2. API 주소, 인증 키 등이 브라우저에 노출되지 않는다.
    3. 데이터 요청 코드가 브라우저로 전송되지 않는다. (JS 용량 감소)

    loading.tsx / error.tsx (같은 폴더에 있는 특수 파일)
    - loading.tsx : await 로 데이터를 기다리는 동안 자동으로 보여줄 화면
    - error.tsx   : 데이터 요청 중 에러가 throw 되면 자동으로 보여줄 화면
*/
import type { User } from '@/lib/users';
import UserCard from './_components/UserCard';

export default async function FetchingPage() {
    // loading.tsx 를 확인하기 위해 1초 지연시킨다. (실제 코드에서는 사용하지 않는다)
    await new Promise((resolve) => setTimeout(resolve, 1000));

    // TODO 1: await fetch 로 회원 목록을 받아 UserCard 로 출력하자.

    // TODO 2: fetch 는 404, 500 응답에도 에러를 던지지 않는다. res.ok 로 확인해서 직접 throw 하자.
    //         주소를 일부러 틀리게 바꿔서(users -> userss) error.tsx 가 보이는지 확인하자.

    const users: User[] = [];

    return (
        <>
            <h1>03. 서버 컴포넌트에서 데이터 가져오기</h1>
            <p>useState, useEffect 없이 서버에서 데이터를 받아 HTML 로 만들어 보낸다. (페이지 소스 보기로 확인)</p>
            <div>
                {users.map((user) => (
                    <UserCard key={user.id} user={user} />
                ))}
            </div>
        </>
    );
}
