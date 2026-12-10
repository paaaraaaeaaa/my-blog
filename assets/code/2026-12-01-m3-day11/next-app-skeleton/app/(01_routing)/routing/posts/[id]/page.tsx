/*
    동적 라우트 (Dynamic Route) - app/(01_routing)/routing/posts/[id]/page.tsx

    폴더 이름을 [변수명] 으로 만들면, 그 자리에 오는 어떤 값이든 하나의 page.tsx 가 처리한다.
        /routing/posts/1    ->  params = { id: '1' }
        /routing/posts/abc  ->  params = { id: 'abc' }

    React 수업과 비교
    react-router-dom : <Route path="posts/:id"/>  +  const { id } = useParams();
    Next.js          : [id] 폴더                  +  const { id } = await params;

    주의
    1. params 는 Promise 이다. -> 컴포넌트를 async 로 만들고 await 로 꺼낸다. (Next.js 15 부터)
    2. URL 에서 온 값이므로 항상 문자열(string)이다. 숫자로 쓰려면 Number() 로 변환한다.

    notFound() (next/navigation)
    호출하면 즉시 렌더링을 멈추고 not-found.tsx 화면을 보여준다. (404)
*/
import Link from 'next/link';
import { notFound } from 'next/navigation';
import { getPost } from '@/lib/posts';

// TODO 1: params 의 타입을 지정하자. [id] 폴더이므로 { id: string } 을 담은 Promise 이다.
type Props = {
    params : Promise<{ id: string }>;
};

// TODO 2: 매개변수로 params 를 받고, params 에서 id 를 꺼내 console.log 로 확인하자. (브라우저가 아닌 "터미널"에 출력된다)
export default async function PostDetailPage({ params }: Props) {

    // 구조분해 할당으로 params 내부에 id 값을 변수이자 값으로 사용
    const {id} = await params;
    

    // TODO 3: getPost 로 게시글을 찾고, 없으면 notFound() 를 호출하자. (/routing/posts/100 으로 확인)
    //         notFound() 아래에서 post 는 undefined 가 아닌 Post 타입으로 좁혀진다. (notFound 의 반환 타입이 never)
    // url 로 타고 오는 값은 사용자가 조작이 가능하다. ex) posts/skjdflkjsalf
    // 따라서 우리가 가지고 있지 않은 데이터를 요청 시에 404 페이지를 라우팅하는 설정이 중요하다.
    
    // 현재 id 는 url 에서 꺼낸 값이기 때문에 string 타입이다. getPost 의 매개변수는 number 타입이므로 Number() 로 변환한다.
    const post = getPost(Number(id));
    // 일치하는 게시글이 없으면 notFound() 를 호출하여 404 페이지를 보여준다.
    if (!post) notFound();
    

    // ___ 자리에 게시글 정보를 출력하자.
    return (
        <>
            <h2>{post.title}</h2>
            <p>작성자 : {post.author}</p>
            <p className="box">{post.content}</p>
            <Link href="/routing/posts">목록으로</Link>
        </>
    );
}
