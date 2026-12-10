/*
    02. 서버 컴포넌트 (Server Component)

    App Router 의 모든 컴포넌트는 "기본적으로 서버 컴포넌트" 이다. (아무것도 적지 않으면 서버 컴포넌트)

    특징
    1. 서버에서만 실행된다.
       - 실행 결과(화면)만 브라우저로 전달되고, 컴포넌트의 JS 코드는 브라우저로 전송되지 않는다. -> JS 용량 감소
       - console.log 는 브라우저 콘솔이 아니라 "터미널"(npm run dev 실행 창)에 출력된다.
    2. async 컴포넌트로 만들 수 있다.
       - await 로 DB / API / 파일 데이터를 바로 가져온다. -> useEffect, useState 가 필요 없다. (03 챕터)
    3. 서버의 자원을 직접 사용할 수 있다.
       - 파일 시스템(fs), 데이터베이스, 비밀 환경 변수(API 키 등)
       - 브라우저로 코드가 전달되지 않으므로 비밀 값이 노출되지 않는다.

    할 수 없는 것 (브라우저에서만 의미가 있는 것들)
    - useState, useEffect 등 React 훅
    - onClick, onChange 등 이벤트 핸들러
    - window, document, localStorage 등 브라우저 API
    -> 이런 기능이 필요하면 "클라이언트 컴포넌트"로 만든다. ('use client' - 다음 페이지)
*/
import { readFile } from 'node:fs/promises';
// import { useState } from 'react';

type PackageJson = {
    name: string;
    dependencies: Record<string, string>;   // TS 04 챕터의 유틸리티 타입 Record<키, 값>
};

export default async function ServerComponentPage() {
    // TODO 1: 새로고침 후 브라우저 콘솔과 터미널 중 어디에 출력되는지 확인하자.
    console.log('[서버 컴포넌트] ServerComponentPage 렌더링!');

    // TODO 2: 아래 줄과 파일 위쪽의 import { useState } 주석을 해제해보자.
    //         "useState only works in Client Components" 에러가 발생한다. (서버 컴포넌트에서는 훅 사용 불가)
    // const [count, setCount] = useState(0);

    // TODO 3: 서버의 파일(package.json)을 직접 읽어서 화면에 출력하자.

    // TODO 4: .env 파일의 SECRET_API_KEY 를 읽어 터미널에 출력하자. (서버에서는 읽을 수 있다)
    //         화면(JSX)에 출력하면 HTML 에 담겨 브라우저로 전달되므로 비밀 값은 화면에 쓰지 않는다.

    return (
        <>
            <h1>02. 서버 컴포넌트</h1>

            <div className="server">
                <h3>서버에서 읽은 package.json</h3>
                <p>프로젝트 이름 : ___</p>
                <p>next 버전 : ___</p>
                <p>렌더링 시각 : {new Date().toLocaleTimeString('ko-KR')}</p>
            </div>

            {/*
                TODO 5: 개발자 도구 Network 탭 -> JS 파일 목록을 확인해보자.
                        이 컴포넌트의 코드(readFile 등)는 브라우저로 전송되지 않는다.
            */}
        </>
    );
}
