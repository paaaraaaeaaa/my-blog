/*
    토글 - 클라이언트 컴포넌트
    열기 / 닫기 상태(state)만 관리하고, 보여줄 내용은 children 으로 전달받는다.
    -> children 자리에 "서버 컴포넌트"를 넣을 수 있다.
       (이 파일에서 서버 컴포넌트를 직접 import 하면, 그 컴포넌트도 클라이언트 컴포넌트가 되어버린다.)
*/
'use client';

import { useState, type ReactNode } from 'react';

type Props = {
    title: string;
    children: ReactNode;
    onToggle?: () => void;   // 클라이언트 컴포넌트끼리는 함수를 전달할 수 있다. (서버 -> 클라이언트는 불가)
};

export default function Toggle({ title, children, onToggle }: Props) {
    const [isOpen, setIsOpen] = useState(false);

    const onClickHandler = () => {
        setIsOpen((prev) => !prev);
        onToggle?.();
    };

    return (
        <div className="client">
            <button onClick={onClickHandler}>
                {isOpen ? '▲ 닫기' : '▼ 열기'} - {title}
            </button>
            {isOpen && children}
        </div>
    );
}
