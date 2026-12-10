/*
    01. 라우팅 시스템 - App Router

    Next.js 의 라우터는 두 가지다.
    - App Router   : app 폴더 (Next 13+, 현재 권장 방식) <- 이 수업에서 배우는 방식
    - Pages Router : pages 폴더 (예전 방식, 지금도 지원). 기존 프로젝트에서 getServerSideProps 등을 보면 이 방식이다.

    파일 기반 라우팅 (File-based Routing)
    React 수업에서는 App.jsx 에 <Route path="..." element={...}/> 를 직접 등록했다.
    Next.js 는 app 폴더 안의 "폴더 구조"가 곧 URL 이 된다. 라우터 설정 코드가 없다.

        app/page.tsx                                  ->  /
        app/(01_routing)/routing/page.tsx             ->  /routing
        app/(01_routing)/routing/about/page.tsx       ->  /routing/about
        app/(01_routing)/routing/posts/[id]/page.tsx  ->  /routing/posts/1, /routing/posts/2 ...  (동적 라우트)

        (01_routing) 처럼 괄호로 감싼 폴더는 URL 에 포함되지 않는다. (라우트 그룹 - 아래 특수 폴더 참고)
        수업 프로젝트는 챕터 순서대로 폴더를 정렬하기 위해 사용했다.

    규칙
    1. 폴더 = URL 경로, 폴더 안의 page.tsx = 그 주소에서 보여줄 화면
    2. page.tsx 가 없는 폴더는 URL 로 접근할 수 없다. (컴포넌트 등을 같이 두어도 안전하다)
    3. page.tsx 는 컴포넌트를 export default 해야 한다.

    특수 파일 (파일 이름이 정해져 있다)
    | 파일           | 역할                                         | 챕터 |
    |---------------|---------------------------------------------|------|
    | page.tsx       | 해당 주소의 화면                              | 01   |
    | layout.tsx     | 하위 페이지를 감싸는 공통 레이아웃              | 01   |
    | not-found.tsx  | 404 화면                                    | 01   |
    | loading.tsx    | 페이지를 준비하는 동안 보여줄 로딩 화면          | 03   |
    | error.tsx      | 에러가 발생했을 때 보여줄 화면                  | 03   |

    특수 폴더
    - _폴더   : 프라이빗 폴더. 라우팅에서 제외된다.                       ex) app/_components
    - (폴더)  : 라우트 그룹. URL 에 포함되지 않고 폴더 정리용으로만 쓴다.   ex) app/(01_routing)/routing -> /routing
    - [폴더]  : 동적 라우트. 주소의 값을 변수로 받는다.                   ex) app/posts/[id]

    Link (next/link)
    <a href> 는 페이지 전체를 새로 불러오지만, Link 는 새로고침 없이 필요한 부분만 교체한다.
    react-router-dom : <Link to="/about">   ->   Next.js : <Link href="/about">
*/
import Link from 'next/link';

export default function RoutingPage() {
    return (
        <>
            <h2>App Router 개요</h2>
            <p>이 페이지의 위치는 app/(01_routing)/routing/page.tsx 이고, 주소는 /routing 이다.</p>

            {/*
                TODO 1: app/(01_routing)/routing/about/page.tsx 파일을 만들고 /routing/about 으로 접속해보자.
                TODO 2: 아래에 Link 와 a 태그로 각각 /routing/about 으로 이동해보자.
                        a 태그는 화면이 깜빡이며 새로고침되고, Link 는 새로고침 없이 이동한다.
                        (개발자 도구 Network 탭에서 차이를 확인해보자)
            */}

            {/*
                TODO 3: 존재하지 않는 주소(/routing/abc)로 접속해 app/not-found.tsx 가 보이는지 확인하자.

                참고 : 배포(build) 환경의 Link 는 화면에 보이는 링크의 페이지를 미리 불러온다. (prefetch -> 클릭 시 즉시 이동)
                       없는 주소라서 미리 불러오면 404 에러가 콘솔에 찍히므로 prefetch={false} 로 끈다.
            */}
            <Link href="/routing/abc" prefetch={false}>
                없는 페이지로 이동
            </Link>
        </>
    );
}
