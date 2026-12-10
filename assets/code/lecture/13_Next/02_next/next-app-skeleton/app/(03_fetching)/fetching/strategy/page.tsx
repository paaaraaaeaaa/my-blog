/*
    데이터 렌더링 전략 - "HTML 을 언제 만들 것인가?"

    | 전략 | 이름                              | HTML 을 만드는 시점                 | 사용 예                     |
    |------|-----------------------------------|-------------------------------------|-----------------------------|
    | CSR  | Client Side Rendering             | 브라우저에서 JS 실행 후              | 관리자 화면, 마이페이지     |
    | SSR  | Server Side Rendering             | 요청이 올 때마다 서버에서            | 실시간 주문 현황, 검색 결과 |
    | SSG  | Static Site Generation            | 빌드할 때 한 번 (이후 재사용)        | 회사 소개, 공지, 블로그 글  |
    | ISR  | Incremental Static Regeneration   | SSG + 정해진 시간마다 다시 만든다    | 상품 목록, 뉴스 목록        |

    - SSG 는 미리 만들어 둔 HTML 을 그대로 주므로 가장 빠르다. 하지만 데이터가 바뀌어도 반영되지 않는다.
    - SSR 은 항상 최신 데이터를 보여주지만, 요청마다 서버가 일을 해야 하므로 느리고 서버 부담이 크다.
    - ISR 은 둘의 절충안이다. 정해진 시간(revalidate) 동안은 저장된 HTML 을 주고, 시간이 지나면 새로 만든다.

    App Router 에서 전략을 정하는 방법
    1. 페이지 파일에서 "라우트 세그먼트 설정" 변수를 export 한다.
        export const dynamic = 'force-static';   // SSG
        export const dynamic = 'force-dynamic';  // SSR
        export const revalidate = 10;            // ISR (10초)
    2. fetch 의 옵션으로 정한다. (요청 단위)
        fetch(url, { cache: 'force-cache' });       // 결과를 저장해서 재사용 (SSG)
        fetch(url, { cache: 'no-store' });          // 매번 새로 요청 (SSR)
        fetch(url, { next: { revalidate: 10 } });   // 10초마다 새로 요청 (ISR)

    Pages Router (예전 방식) 와 비교 - 기존 프로젝트에서 보게 되는 함수
    getStaticProps                    -> SSG
    getStaticProps + revalidate: 10   -> ISR
    getServerSideProps                -> SSR

    !!! 중요 !!!
    개발 모드(npm run dev)에서는 코드 수정을 바로 반영하기 위해 "모든 페이지를 요청마다 새로" 만든다.
    전략의 차이는 배포용으로 빌드해야 확인할 수 있다.
        npm run build
        npm run start     -> http://localhost:3000/fetching/strategy
*/
import Link from 'next/link';

export default function StrategyPage() {
    return (
        <>
            <h1>03. 데이터 렌더링 전략</h1>
            <p>각 페이지에서 새로고침(F5)을 여러 번 하며 렌더링 시각과 게시글 번호를 비교하자.</p>
            <p className="error">개발 모드(npm run dev)에서는 전부 새로 만들어진다. npm run build → npm run start 로 확인한다.</p>
            <ul>
                <li>
                    <Link href="/fetching/strategy/ssg">SSG</Link> : 계속 같은 값 (처음 만든 HTML 재사용)
                </li>
                <li>
                    <Link href="/fetching/strategy/ssr">SSR</Link> : 새로고침할 때마다 바뀜
                </li>
                <li>
                    <Link href="/fetching/strategy/isr">ISR</Link> : 10초가 지난 뒤 새로고침하면 바뀜
                </li>
                <li>
                    <Link href="/fetching/csr">CSR</Link> : 브라우저에서 요청 (앞 페이지)
                </li>
            </ul>
        </>
    );
}
