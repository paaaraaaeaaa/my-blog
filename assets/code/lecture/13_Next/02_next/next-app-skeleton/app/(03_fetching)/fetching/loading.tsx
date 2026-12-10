/*
    loading.tsx - 로딩 화면

    같은 폴더의 page.tsx 가 데이터를 기다리는(await) 동안 자동으로 이 화면이 먼저 보인다.
    데이터가 준비되면 page.tsx 의 화면으로 교체된다.
    React 수업의 if (users.length === 0) return <h3>불러오는 중...</h3>; 을 대신한다.

    내부적으로는 page.tsx 를 React 의 <Suspense fallback={<Loading/>}> 으로 감싼 것과 같다.
    하위 폴더(/fetching/csr, /fetching/strategy ...)의 페이지에도 적용된다.
*/
export default function Loading() {
    return (
        <>
            <h3>불러오는 중...</h3>
            <p>(app/(03_fetching)/fetching/loading.tsx)</p>
        </>
    );
}
