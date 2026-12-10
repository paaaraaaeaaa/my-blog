/*
    회원가입 폼 - useActionState

    React 수업(03_event.jsx)의 회원가입 폼
    - useState 로 { username, email } 을 관리하고, onChange 로 입력할 때마다 state 를 변경했다.

    Server Action + useActionState
        const [state, formAction, isPending] = useActionState(서버함수, 초기상태);
    - state      : Server Action 이 반환한 값 (에러 메세지, 성공 메세지 등)
    - formAction : <form action={formAction}> 에 연결할 함수
    - isPending  : Server Action 이 실행 중이면 true -> 버튼 비활성화, 로딩 문구에 사용
    -> 입력값은 state 로 관리하지 않는다. 제출할 때 FormData 로 한 번에 서버에 전달된다.

    useActionState 는 훅이므로 이 컴포넌트는 클라이언트 컴포넌트이다.
    Server Action 은 클라이언트 컴포넌트에서도 import 해서 사용할 수 있다. (실행은 서버에서)
*/
'use client';

import { useActionState } from 'react';
import { signup } from './actions';
import type { SignupState } from './types';

const initialState: SignupState = {
    success: false,
    message: '',
};

export default function SignupForm() {
    // TODO 1: useActionState 에 signup 과 초기 상태를 전달하자.

    return (
        <form className="client" style={{ width: 400 }}>
            <div>
                <input name="username" placeholder="이름" />
            </div>
            <div>
                <input name="email" placeholder="이메일" />
            </div>

            {/* TODO 2: 처리 중에는 버튼을 비활성화하고 문구를 바꾸자. */}
            <button type="submit">회원가입</button>

            {/* TODO 3: Server Action 이 반환한 message 를 출력하자. */}
        </form>
    );
}
