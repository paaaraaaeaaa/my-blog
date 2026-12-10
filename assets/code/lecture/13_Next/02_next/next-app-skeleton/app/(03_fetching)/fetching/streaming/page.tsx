/*
    스트리밍 (Streaming) 과 Suspense

    SSR 의 단점 : 페이지 안의 데이터를 "전부" 받아야 HTML 을 보낼 수 있다.
                 가장 느린 API 하나 때문에 페이지 전체가 늦게 보인다.

    스트리밍 : 준비된 부분부터 먼저 보내고, 느린 부분은 준비되는 대로 이어서 보낸다.
    -> 느린 컴포넌트를 <Suspense fallback={로딩 화면}> 으로 감싸기만 하면 된다.

    loading.tsx 는 "페이지 전체"를 Suspense 로 감싼 것이고,
    <Suspense> 를 직접 쓰면 "원하는 부분만" 따로 로딩 처리를 할 수 있다.
*/
import { Suspense } from 'react';

// 요청마다 새로 만들어야 스트리밍을 확인할 수 있다. (빌드 후에도 확인 가능하도록)
export const dynamic = 'force-dynamic';

function sleep(ms: number): Promise<void> {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

type SlowBoxProps = {
    label: string;
    delay: number;
};

// 응답이 느린 API 를 흉내 내는 서버 컴포넌트
async function SlowBox({ label, delay }: SlowBoxProps) {
    await sleep(delay);
    return (
        <div className="box">
            {label} 데이터 도착! ({delay / 1000}초 걸림)
        </div>
    );
}

export default function StreamingPage() {
    return (
        <>
            <h1>03. 스트리밍 (Suspense)</h1>
            <p>이 문장은 바로 보인다. 아래 영역들은 준비되는 순서대로 나타난다.</p>

            {/*
                TODO 1: 먼저 Suspense 없이 SlowBox 두 개를 배치해보자. -> 3초 동안 페이지 전체가 보이지 않는다.
                TODO 2: 각각을 Suspense 로 감싸고 fallback 을 지정하자. -> 1초, 3초에 나누어 나타난다.
            */}
        </>
    );
}
