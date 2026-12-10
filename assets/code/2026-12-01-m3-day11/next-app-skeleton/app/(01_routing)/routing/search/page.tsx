/*
    쿼리 스트링 (searchParams) - /routing/search?keyword=Next

    page.tsx 는 props 로 params(동적 라우트 값) 외에 searchParams(? 뒤의 값)도 받는다.
        /routing/search?keyword=Next&page=2  ->  searchParams = { keyword: 'Next', page: '2' }
    params 와 마찬가지로 Promise 이므로 await 로 꺼낸다.

    Form (next/form)
    <form> 을 GET 방식으로 제출하면 입력값이 쿼리 스트링으로 붙어서 이동한다.   ?keyword=입력값
    next/form 의 Form 을 사용하면 새로고침 없이(Link 처럼) 이동한다.
    -> 검색어를 useState 로 관리하지 않아도 된다. URL 자체가 상태(state)가 된다.
       (검색 결과 주소를 복사해서 다른 사람에게 보내도 같은 결과가 보인다.)
*/
import Form from 'next/form';
import Link from 'next/link';
import { posts } from '@/lib/posts';

type Props = {
    // ?keyword= 가 없을 수도 있으므로 선택적 속성
    searchParams: Promise<{ keyword?: string }>;
};

export default async function SearchPage({ searchParams }: Props) {
    // TODO 1: searchParams 에서 keyword 를 꺼내자. 없으면 빈 문자열을 기본값으로 사용한다.
    const {keyword = ''} = await searchParams;

    // TODO 2: 제목에 keyword 가 포함된 게시글만 걸러내자.
    // includes=(전달인자.) 해당 값이 전달인자를 포함하는 지를 확인한다.
    // result 에 담기는 값 : 검색어를 포함하는 게시글 배열
    const result = posts.filter(post => post.title.includes(keyword));

    return (
        <>
            <h2>게시글 검색</h2>

            {/* TODO 3: action 에 이동할 주소를, input 의 name 에 쿼리 스트링 이름(keyword)을 지정하자. */}
            <Form action="/routing/search">
                {/* 
                    input 태그의 name 속성은 입력한 값의 key 값을 지정한다. 
                    name, value ⭐⭐⭐⭐⭐⭐ 속성이 중요하다. 
                    /routing/search?keyword=사용자입력값 
                */}
                <input name="keyword" value={keyword} placeholder="제목 검색" />
                <button type="submit">검색</button>
            </Form>

            <p>
                검색어 : <b>{keyword || '(전체)'}</b> / 결과 {result.length}건
            </p>
            <ul>
                {result.map((post) => (
                    <li key={post.id}>
                        <Link href={`/routing/posts/${post.id}`}>{post.title}</Link>
                    </li>
                ))}
            </ul>
        </>
    );
}
