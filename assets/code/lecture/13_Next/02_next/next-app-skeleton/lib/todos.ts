/*
    할 일 저장소 (04. Server Actions 챕터에서 사용)

    실제 프로젝트라면 DB(MySQL, Oracle 등)에 저장하겠지만,
    수업에서는 서버 메모리(배열 변수)를 DB 대신 사용한다.
    -> 서버를 껐다 켜거나 이 파일을 수정하면 처음 데이터로 초기화된다.

    이 파일은 서버(서버 컴포넌트, Server Actions)에서만 import 한다.
*/
export type Todo = {
    id: number;
    title: string;
};

let todos: Todo[] = [
    { id: 1, title: 'TypeScript 복습하기' },
    { id: 2, title: 'App Router 정리하기' },
    { id: 3, title: 'Server Actions 배우기' },
];

let nextId = 4;

export function getTodos(): Todo[] {
    return todos;
}

export function addTodo(title: string): Todo {
    const todo: Todo = { id: nextId++, title };
    todos = [...todos, todo];
    return todo;
}

export function removeTodo(id: number): void {
    todos = todos.filter((todo) => todo.id !== id);
}

