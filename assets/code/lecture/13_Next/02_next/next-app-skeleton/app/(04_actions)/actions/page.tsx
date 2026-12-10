/*
    04. Server Actions - 할 일 목록

    React 수업에서 데이터를 "변경"하려면?
    1. 백엔드에 POST / DELETE API 를 만든다. (Spring Controller 등)
    2. 프론트에서 useState 로 입력값을 관리하고, onSubmit 에서 fetch 로 API 를 호출한다.
    3. 응답이 오면 목록을 다시 요청하거나 state 를 직접 수정한다.

    Server Actions 를 사용하면
    1. 'use server' 함수를 만든다. (actions.ts)
    2. <form action={서버함수}> 로 연결한다.
    3. 서버 함수 안에서 revalidatePath 를 호출하면 화면이 최신 데이터로 다시 그려진다.
    -> API 주소, fetch, useState, onSubmit, e.preventDefault() 가 모두 필요 없다.
    -> JS 가 로딩되기 전에도(또는 JS 가 꺼져 있어도) 일반 HTML form 처럼 동작한다.

    이 페이지는 서버 컴포넌트이다.
    - 데이터 조회 : 서버 컴포넌트에서 바로 읽는다.   (03 챕터)
    - 데이터 변경 : Server Action 으로 처리한다.      (04 챕터)
*/
import { getTodos } from '@/lib/todos';
import { createTodo, deleteTodo } from './actions';
import SubmitButton from './SubmitButton';

export default function ActionsPage() {
    const todos = getTodos();

    return (
        <>
            <h1>04. Server Actions - 할 일 목록</h1>

            {/* TODO 1: form 의 action 에 createTodo 를 연결하자. input 의 name 이 FormData 의 키가 된다. */}
            <form>
                <input name="title" placeholder="할 일을 입력하세요" required />
                <SubmitButton>추가</SubmitButton>
            </form>

            <ul>
                {todos.map((todo) => (
                    <li key={todo.id} style={{ margin: '6px 0' }}>
                        {todo.title}{' '}
                        {/* TODO 2: bind 로 todo.id 를 넣은 deleteTodo 를 form 에 연결하자. */}
                        <form style={{ display: 'inline' }}>
                            <button type="submit">삭제</button>
                        </form>
                    </li>
                ))}
            </ul>

            <p>총 {todos.length}개</p>

            {/*
                TODO 3: 할 일을 추가한 뒤 터미널 로그를 확인하자. (Server Action 은 서버에서 실행된다)
                TODO 4: actions.ts 의 revalidatePath 를 주석 처리하고 추가해보자. 화면이 바로 바뀌는가?
            */}
        </>
    );
}
