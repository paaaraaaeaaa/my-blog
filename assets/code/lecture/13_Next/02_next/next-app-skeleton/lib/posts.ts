/*
    게시글 더미 데이터 (01. 라우팅 챕터에서 사용)
    실제 프로젝트라면 DB 또는 백엔드 API 에서 가져오는 데이터이다.

    lib 폴더
    app 폴더 밖에 있으므로 라우팅과 관계 없다. 공통으로 쓰는 함수, 데이터, 타입을 모아둔다.
    import 할 때 '@/lib/posts' 처럼 @ 로 프로젝트 최상위 경로를 표현할 수 있다. (tsconfig.json 의 paths 설정)
*/
export type Post = {
    id: number;
    title: string;
    content: string;
    author: string;
};

export const posts: Post[] = [
    { id: 1, title: 'Next.js 시작하기', content: 'Next.js 는 React 프레임워크이다.', author: '홍길동' },
    { id: 2, title: 'App Router 이해하기', content: '폴더 구조가 곧 URL 이 된다.', author: '유관순' },
    { id: 3, title: '동적 라우트', content: '[id] 폴더로 동적인 주소를 처리한다.', author: '이순신' },
    { id: 4, title: '서버 컴포넌트', content: '컴포넌트가 서버에서 실행된다.', author: '홍길동' },
    { id: 5, title: 'Server Actions', content: 'API 없이 서버 함수를 호출한다.', author: '유관순' },
];

export function getPost(id: number): Post | undefined {
    return posts.find((post) => post.id === id);
}
