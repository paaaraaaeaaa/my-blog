/*
    서버 컴포넌트 안에서 클라이언트 컴포넌트 사용하기

    이 page.tsx 는 'use client' 가 없으므로 서버 컴포넌트이다.
    서버 컴포넌트는 클라이언트 컴포넌트(Counter)를 import 해서 자유롭게 사용할 수 있다.

    언제 무엇을 쓸까?
    | 필요한 기능                                   | 서버 컴포넌트 | 클라이언트 컴포넌트 |
    |-----------------------------------------------|:-------------:|:-------------------:|
    | 데이터 가져오기 (DB, API)                     |       O       |    △ (useEffect)    |
    | 비밀 값 사용 (API 키, 토큰)                   |       O       |          X          |
    | useState, useEffect 등 훅                     |       X       |          O          |
    | onClick, onChange 등 이벤트                   |       X       |          O          |
    | 브라우저 API (window, localStorage)           |       X       |          O          |

    -> 기본은 서버 컴포넌트로 만들고, "상호작용이 필요한 부분만" 클라이언트 컴포넌트로 분리한다.
*/
import Counter from './Counter';

export default function ClientComponentPage() {
    console.log('[서버 컴포넌트] ClientComponentPage 렌더링!');

    return (
        <>
            <h1>02. 클라이언트 컴포넌트</h1>

            <div className="server">
                <p>파란 점선 영역 : 서버 컴포넌트 (page.tsx)</p>

                {/* TODO 4: Counter 를 두 개 배치하고 서로 다른 title, initialCount 를 전달하자. 각자 state 를 가진다. */}
            </div>
        </>
    );
}
