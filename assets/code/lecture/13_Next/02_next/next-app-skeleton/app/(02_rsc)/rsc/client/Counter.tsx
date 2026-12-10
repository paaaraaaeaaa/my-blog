/*
    클라이언트 컴포넌트 (Client Component)

    'use client'
    파일의 맨 위(import 보다 먼저)에 작성하면 이 파일의 컴포넌트는 "클라이언트 컴포넌트"가 된다.
    -> React 수업에서 만든 컴포넌트와 똑같이 useState, useEffect, onClick 등을 사용할 수 있다.

    클라이언트 컴포넌트도 처음 접속할 때는 서버에서 한 번 HTML 로 만들어진다. (첫 화면을 빠르게 보여주기 위해)
    그 후 브라우저에서 JS 가 연결되어(Hydration, 하이드레이션) 버튼 클릭 등이 동작하게 된다.
    -> 그래서 console.log 가 터미널에 한 번, 브라우저 콘솔에도 출력된다.

    'use client' 는 "경계(boundary)" 이다.
    이 파일이 import 하는 다른 컴포넌트 / 모듈도 모두 클라이언트 코드(브라우저로 전송되는 JS)에 포함된다.
*/
'use client';

import { useState } from 'react';

type Props = {
    title: string;
    initialCount?: number;
};

export default function Counter({ title, initialCount = 0 }: Props) {
    // TODO 2: useState<number> 로 count 를 만들고 버튼으로 증가 / 감소시키자.
    const count = initialCount;

    // TODO 1: 새로고침 후 브라우저 콘솔과 터미널을 모두 확인하자. 버튼을 누를 때는 브라우저 콘솔에만 출력된다.
    console.log('[클라이언트 컴포넌트] Counter 렌더링! count :', count);

    /*
        TODO 3: 클라이언트 컴포넌트에서 환경 변수를 읽어보자.
                NEXT_PUBLIC_ 으로 시작하는 값은 브라우저로 보내는 JS 에 포함되므로 읽을 수 있다.

        주의! 비밀 값(SECRET_API_KEY)은 클라이언트 컴포넌트에서 절대 사용하지 않는다.
        클라이언트 컴포넌트도 첫 화면은 서버에서 HTML 로 만들어지기 때문에,
        렌더링에 사용하면 서버의 비밀 값이 HTML 에 그대로 찍혀서 브라우저로 전달된다. (페이지 소스 보기로 노출)
        -> 비밀 값은 서버 컴포넌트 / Server Actions(04 챕터) 에서만 사용한다.
    */

    return (
        <div className="client">
            <h3>{title}</h3>
            <h2>count : {count}</h2>
            <button>- 1</button>
            <button>+ 1</button>
            <p>NEXT_PUBLIC_APP_NAME : ___</p>
        </div>
    );
}
