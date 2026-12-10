/*
    렌더링 전략 페이지(SSG / SSR / ISR)에서 공통으로 사용하는 화면 (미리 제공)
    - 렌더링 시각 : 서버에서 이 페이지(HTML)가 만들어진 시각
    - 게시글     : 렌더링할 때마다 1~100번 중 무작위 번호의 게시글을 요청한다.
    새로고침을 해서 두 값이 바뀌는지, 그대로인지 확인한다.

    이 컴포넌트의 fetch 도 페이지의 렌더링 전략 설정(dynamic, revalidate)을 그대로 따른다.
*/
import Link from 'next/link';

type RandomPost = {
    id: number;
    title: string;
};

type Props = {
    strategy: string;
    description: string;
};

export default async function RenderInfo({ strategy, description }: Props) {
    const randomId = Math.floor(Math.random() * 100) + 1;
    const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${randomId}`);
    const post: RandomPost = await res.json();

    return (
        <>
            <h1>{strategy}</h1>
            <p>{description}</p>
            <div className="box">
                <p>렌더링 시각 : {new Date().toLocaleTimeString('ko-KR')}</p>
                <p>
                    게시글 {post.id}번 : {post.title}
                </p>
            </div>
            <p>
                <Link href="/fetching/strategy/ssg">SSG</Link> | <Link href="/fetching/strategy/ssr">SSR</Link> |{' '}
                <Link href="/fetching/strategy/isr">ISR</Link> | <Link href="/fetching/strategy">설명으로</Link>
            </p>
        </>
    );
}
