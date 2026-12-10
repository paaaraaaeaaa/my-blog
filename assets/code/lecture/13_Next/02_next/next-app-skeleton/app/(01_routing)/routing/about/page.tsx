/*
    중첩 라우트
    - Next 는 폴더 기반의 라우팅 시스템이다.
    - app/routing/about 폴더 구조
    - /    routing    /    about => /routing/about

    /about 폴더는 routing 의 자식이자, app 의 자식이기 때문에 각각의 layout.tsx 파일이 적용되어 있는 것도 확인할 수 있다.
*/

export default function AboutPage() {
    return (
        <>
            <h2>About 페이지</h2>
            <p>이 페이지의 위치는 app/routing/about/page.tsx 파일이다.</p>
        </>
    );
}