/*
    00. Next.js 개요

    React 와 Next.js
    - React   : 화면(UI)을 컴포넌트로 만드는 "라이브러리" 이다.
                라우팅(react-router-dom), 데이터 요청(useEffect + fetch) 등은 직접 골라서 조합해야 했다.
    - Next.js : React 로 웹 서비스를 만들 때 필요한 기능을 모두 갖춘 "프레임워크" 이다.
                1. 파일 기반 라우팅    : 폴더를 만들면 곧 URL 이 된다.            (01 챕터)
                2. 서버 컴포넌트       : 컴포넌트가 서버에서 실행될 수 있다.       (02 챕터)
                3. 데이터 페칭 / 렌더링 : 서버에서 데이터를 받아 HTML 을 만든다.    (03 챕터)
                4. Server Actions    : API 없이 서버 함수를 바로 호출한다.       (04 챕터)

    CSR vs SSR
    - React(Vite) 앱은 CSR(Client Side Rendering) 이다.
      브라우저가 빈 HTML(<div id="root"></div>)과 JS 를 받은 뒤, JS 가 실행되어야 화면이 그려진다.
    - Next.js 는 기본적으로 SSR(Server Side Rendering) 이다.
      서버에서 컴포넌트를 실행해 내용이 채워진 HTML 을 만들어 보내준다.
      -> 첫 화면이 빠르고, 검색엔진(SEO)이 내용을 읽을 수 있다.

    app/page.tsx
    app 폴더 최상위의 page.tsx 는 "/" 주소의 페이지이다. (React 수업의 Main.jsx 역할)
*/

export default function Home() {
    // 이 코드는 브라우저가 아닌 "서버"에서 실행된다. (02 챕터에서 자세히)
    const renderedAt = new Date().toLocaleTimeString('ko-KR');

    return (
        <>
            <h1>Next.js 챕터</h1>
            <p>왼쪽 메뉴에서 챕터를 선택하세요.</p>
            <p>각 챕터 폴더(app/(번호_챕터명)/챕터명)의 TODO 부분을 같이 작성한다.</p>

            {/*
                TODO 1: 브라우저에서 우클릭 -> "페이지 소스 보기"(Ctrl + U) 를 열어보자.
                        React(Vite) 앱은 <div id="root"></div> 만 있었지만,
                        Next.js 는 아래 문장이 이미 HTML 안에 들어 있다. (서버에서 만들어진 HTML)
            */}
            <p className="box">이 문장은 서버에서 {renderedAt} 에 HTML 로 만들어졌습니다.</p>
        </>
    );
}
