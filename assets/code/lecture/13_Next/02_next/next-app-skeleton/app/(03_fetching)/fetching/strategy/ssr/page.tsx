/*
    SSR (Server Side Rendering) - 서버 사이드 렌더링

    요청이 올 때마다 서버에서 데이터를 새로 가져와 HTML 을 새로 만든다.
    -> 새로고침할 때마다 렌더링 시각과 게시글 번호가 바뀐다.

    페이지가 자동으로 SSR 이 되는 경우
    - cookies(), headers() 처럼 "요청마다 달라지는 값"을 사용할 때 (로그인 정보 등)
    - searchParams 를 사용할 때 (01 챕터 검색 페이지)
    - fetch 에 { cache: 'no-store' } 옵션을 사용할 때
*/
import RenderInfo from '../_components/RenderInfo';

// TODO 1: 이 페이지를 요청마다 새로 만드는 라우트 세그먼트 설정을 작성하자.

export default function SsrPage() {
    return <RenderInfo strategy="SSR (서버 사이드 렌더링)" description="요청할 때마다 HTML 을 새로 만든다." />;
}
