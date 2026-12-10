/*
    04. Server Actions - 회원가입 폼 (useActionState)

    할 일 목록(/actions)은 "결과를 화면에 다시 그리는 것"으로 충분했다.
    회원가입처럼 "서버의 처리 결과(검증 에러, 성공 메세지)를 화면에 보여줘야" 할 때는 useActionState 를 사용한다.

    파일 구성
    - page.tsx       : 서버 컴포넌트 (페이지)
    - SignupForm.tsx : 클라이언트 컴포넌트 (useActionState 사용)
    - actions.ts     : Server Action ('use server')
    - types.ts       : 상태 타입
*/
import SignupForm from './SignupForm';

export default function SignupPage() {
    return (
        <>
            <h1>04. Server Actions - 회원가입 폼</h1>
            <p>이름을 1글자만 입력하거나, 이메일에 @ 를 빼고 제출해보자. 검증은 서버(actions.ts)에서 이루어진다.</p>
            <SignupForm />
        </>
    );
}
