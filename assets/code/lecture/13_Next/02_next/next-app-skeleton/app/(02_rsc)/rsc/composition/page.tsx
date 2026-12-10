/*
    서버 컴포넌트 + 클라이언트 컴포넌트 조합 규칙

    1. 서버 -> 클라이언트로 props 전달
       - 문자열, 숫자, boolean, 배열, 일반 객체처럼 "직렬화(JSON 으로 변환) 가능한 값"만 전달할 수 있다.
       - 함수(이벤트 핸들러)는 전달할 수 없다. 서버의 함수를 브라우저로 보낼 수 없기 때문이다.
         (예외 : Server Actions - 04 챕터)

    2. 클라이언트 컴포넌트 안에 서버 컴포넌트 넣기
       - 클라이언트 컴포넌트 파일에서 서버 컴포넌트를 import 하면 안 된다. (클라이언트 컴포넌트로 바뀐다)
       - 대신 서버 컴포넌트(page.tsx)에서 children 으로 넣어준다.
         <Toggle>          <- 클라이언트
             <PostList/>   <- 서버 (서버에서 미리 렌더링된 결과가 전달된다)
         </Toggle>

    3. 'use client' 는 최대한 아래(작은 컴포넌트)에 둔다.
       - 페이지 전체를 클라이언트 컴포넌트로 만들면 서버 컴포넌트의 장점(데이터 페칭, JS 용량 감소)이 사라진다.
       - 게시글 목록은 서버에서, 좋아요 버튼만 클라이언트로!

    색상 구분 : 파란 점선 = 서버 컴포넌트 / 주황 실선 = 클라이언트 컴포넌트
*/
import { posts } from '@/lib/posts';
import LikeButton from './LikeButton';
import Toggle from './Toggle';

// 서버 컴포넌트 (같은 파일 안에 만든 컴포넌트도 'use client' 가 없으면 서버 컴포넌트이다.)
async function PostList() {
    console.log('[서버 컴포넌트] PostList 렌더링!');

    return (
        <ul className="server">
            {posts.map((post) => (
                <li key={post.id}>
                    {post.title} - {post.author}
                </li>
            ))}
        </ul>
    );
}

export default function CompositionPage() {
    return (
        <>
            <h1>02. 컴포넌트 조합</h1>

            <h2>1. 서버 컴포넌트 -&gt; 클라이언트 컴포넌트 props 전달</h2>
            {/* TODO 1: 게시글 카드(서버) 안에 LikeButton(클라이언트)을 넣고 initialLikes 를 props 로 전달하자. */}

            {/*
                TODO 2: 아래 주석을 해제해보자. 서버 컴포넌트에서 클라이언트 컴포넌트로 함수를 전달하면 에러가 발생한다.
                        (Event handlers cannot be passed to Client Component props ...)
            */}
            {/* <Toggle title="함수 전달" onToggle={() => console.log('클릭')}>내용</Toggle> */}

            <h2>2. 클라이언트 컴포넌트의 children 으로 서버 컴포넌트 전달</h2>
            {/* TODO 3: Toggle(클라이언트)의 children 으로 PostList(서버)를 넣자. 열기 버튼을 눌러도 터미널 로그는 다시 찍히지 않는다. */}
        </>
    );
}
