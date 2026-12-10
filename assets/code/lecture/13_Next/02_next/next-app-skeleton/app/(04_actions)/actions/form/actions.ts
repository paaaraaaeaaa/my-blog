/*
    회원가입 Server Action

    useActionState 와 함께 사용하는 Server Action 은 매개변수가 두 개이다.
        async function signup(prevState: 이전상태, formData: FormData): Promise<새상태>
    - prevState : 이전에 반환했던 상태 (처음에는 useActionState 의 초기값)
    - return    : 새로운 상태 -> 화면(SignupForm)의 state 로 들어간다.

    입력값 검증은 반드시 서버에서 한다.
    브라우저의 검증(required, type="email")은 개발자 도구로 쉽게 우회할 수 있기 때문이다.
*/
'use server';

import type { SignupState } from './types';

function sleep(ms: number): Promise<void> {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

export async function signup(prevState: SignupState, formData: FormData): Promise<SignupState> {
    // 처리 중 상태(isPending)를 확인하기 위해 1초 지연 (실제 코드에서는 사용하지 않는다)
    await sleep(1000);

    const username = String(formData.get('username') ?? '').trim();
    const email = String(formData.get('email') ?? '').trim();

    // TODO 1: 입력값을 검증하고, 잘못되었으면 success: false 와 에러 메세지를 반환하자.

    // 실제 프로젝트라면 여기서 DB 에 저장한다.
    console.log('[Server Action] 회원가입 완료 :', username, email);

    // TODO 2: 성공 메세지를 반환하자.
    return { success: false, message: '' };
}
