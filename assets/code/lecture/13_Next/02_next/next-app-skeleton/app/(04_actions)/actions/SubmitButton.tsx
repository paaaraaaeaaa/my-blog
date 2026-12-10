/*
    제출 버튼 - 클라이언트 컴포넌트

    useFormStatus (react-dom)
    이 버튼을 감싸고 있는 <form> 이 제출 중(Server Action 실행 중)인지 알려주는 훅이다.
    - pending : 제출 중이면 true
    - 반드시 <form> "안쪽"의 컴포넌트에서 호출해야 한다.
    - 훅이므로 클라이언트 컴포넌트여야 한다. -> 폼은 서버 컴포넌트, 버튼만 클라이언트 컴포넌트
*/
'use client';

import type { ReactNode } from 'react';
import { useFormStatus } from 'react-dom';

export default function SubmitButton({ children }: { children: ReactNode }) {
    const { pending } = useFormStatus();

    return (
        <button type="submit" disabled={pending}>
            {pending ? '처리 중...' : children}
        </button>
    );
}
