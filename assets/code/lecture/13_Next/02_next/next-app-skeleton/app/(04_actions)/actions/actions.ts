/*
    Server Actions - 서버에서 실행되는 함수

    'use server'
    파일 맨 위에 작성하면, 이 파일에서 export 하는 모든 async 함수가 "Server Action" 이 된다.
    - 클라이언트(브라우저)에서 호출해도 실제 실행은 서버에서 이루어진다.
    - Next.js 가 내부적으로 POST 요청을 만들어 서버의 함수를 호출해준다.
    -> 백엔드 API(Controller) 를 따로 만들고 fetch('/api/...', { method: 'POST' }) 하던 과정이 사라진다.

    규칙
    1. 'use server' 파일에서는 async 함수만 export 할 수 있다. (타입, 상수 등은 다른 파일에 둔다)
    2. <form action={함수}> 로 연결하면, 함수의 매개변수로 FormData(입력값 묶음)가 전달된다.
    3. 서버에서 실행되므로 DB, 비밀 키 등을 안전하게 사용할 수 있다.
       단, 누구나 호출할 수 있는 공개 POST API 와 같으므로 입력값 검증과 권한 확인은 반드시 서버에서 한다.

    revalidatePath(경로)
    데이터가 바뀌었으니 해당 경로의 화면을 다시 만들라고 Next.js 에 알려준다.
    호출하지 않으면 데이터는 바뀌었지만 화면은 이전 상태로 남을 수 있다.
*/
'use server';

import { revalidatePath } from 'next/cache';
import { addTodo, removeTodo } from '@/lib/todos';

function sleep(ms: number): Promise<void> {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

// TODO 1: FormData 에서 title 을 꺼내 할 일을 추가하고, /actions 화면을 다시 만들자.
export async function createTodo(formData: FormData) {
    // 이 로그는 브라우저가 아닌 "터미널"에 출력된다.
    console.log('[Server Action] createTodo 실행');

    // 처리 중 상태(SubmitButton)를 확인하기 위해 0.5초 지연 (실제 코드에서는 사용하지 않는다)
    await sleep(500);

    // formData.get() 의 반환 타입은 FormDataEntryValue | null (= string | File | null)
    // -> TS 03 챕터의 타입 좁히기로 문자열인지 확인한다.
}

/*
    TODO 2: 삭제 함수를 작성하자.
            폼 입력값이 아닌 id 가 필요하므로, 화면에서 bind 로 id 를 미리 넣어서 전달한다.
            <form action={deleteTodo.bind(null, todo.id)}>   ->   deleteTodo(todo.id) 로 호출된다.
*/
export async function deleteTodo(id: number) {}
