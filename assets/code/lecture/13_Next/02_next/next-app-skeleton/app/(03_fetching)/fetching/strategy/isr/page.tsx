/*
    ISR (Incremental Static Regeneration) - 점진적 정적 재생성

    SSG 처럼 만들어 둔 HTML 을 재사용하다가, revalidate 로 정한 시간(초)이 지나면 다시 만든다.

    동작 순서 (stale-while-revalidate)
    1. 빌드 : HTML 을 만들어 저장한다. (SSG 와 같다)
    2. 10초 이내 요청 : 저장된 HTML 을 그대로 보여준다.
    3. 10초가 지난 후 첫 요청 : 일단 "이전 HTML" 을 보여주고, 뒤에서 새 HTML 을 만든다.
    4. 그 다음 요청 : 새로 만들어진 HTML 을 보여준다.
    -> 10초가 지나고 새로고침을 "두 번" 해야 바뀐 값이 보인다.
*/
import RenderInfo from '../_components/RenderInfo';

// TODO 1: 10초마다 페이지를 다시 만들도록 설정하자.

export default function IsrPage() {
    return <RenderInfo strategy="ISR (점진적 정적 재생성)" description="10초마다 HTML 을 새로 만든다." />;
}
