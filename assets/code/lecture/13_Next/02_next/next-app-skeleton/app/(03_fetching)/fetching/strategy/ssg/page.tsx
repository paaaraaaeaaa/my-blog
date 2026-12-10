/*
    SSG (Static Site Generation) - 정적 생성

    "빌드할 때" HTML 을 한 번 만들어 두고, 모든 사용자에게 같은 HTML 을 재사용한다.
    -> 새로고침해도 렌더링 시각과 게시글 번호가 바뀌지 않는다. (npm run build -> npm run start 로 확인)

    참고 : 동적 API(cookies(), headers(), searchParams)를 사용하지 않는 페이지는
           아무 설정을 하지 않아도 Next.js 가 정적 페이지(SSG)로 만든다.
*/
import RenderInfo from '../_components/RenderInfo';

// TODO 1: 이 페이지를 정적 페이지로 만드는 라우트 세그먼트 설정을 작성하자.

export default function SsgPage() {
    return <RenderInfo strategy="SSG (정적 생성)" description="한 번 만든 HTML 을 계속 재사용한다." />;
}
