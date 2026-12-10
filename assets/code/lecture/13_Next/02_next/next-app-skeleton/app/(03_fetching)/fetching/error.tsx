/*
    error.tsx - 에러 화면

    같은 폴더(와 하위 폴더)의 페이지에서 에러가 throw 되면, 페이지 대신 이 화면을 보여준다.
    -> 에러가 나도 앱 전체가 멈추지 않고 이 영역만 에러 화면으로 바뀐다. (Navbar 는 그대로)

    규칙
    1. 반드시 클라이언트 컴포넌트여야 한다. ('use client' - 다시 시도 버튼 등 상호작용이 필요하기 때문)
    2. props 로 error(발생한 에러)와 reset(다시 렌더링을 시도하는 함수)을 받는다.

    참고 : 배포(production) 환경에서는 보안을 위해 서버의 에러 메세지 대신 일반적인 메세지가 전달된다.
*/
'use client';

type Props = {
    error: Error & { digest?: string };
    reset: () => void;
};

export default function FetchingError({ error, reset }: Props) {
    return (
        <>
            <h3 className="error">에러가 발생했습니다.</h3>
            <p>{error.message}</p>
            <button onClick={() => reset()}>다시 시도</button>
        </>
    );
}
