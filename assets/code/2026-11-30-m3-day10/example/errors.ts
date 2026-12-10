// 예시 코드 (수업 코드 아님): tsc 가 실행 전에 잡아내는 오류를 한 파일에 모았다.
// npx tsc --noEmit 으로 검사하면 아래 다섯 줄에서 오류가 난다. (결과는 run-results.txt)
function ts(a: number, b: number): number { return a + b; }
ts(10, '20');                                         // 1) number 자리에 string

let menu: { readonly id: number; name: string; email?: string } = { id: 1, name: 'paraea' };
menu.id = 2;                                          // 2) readonly 속성 수정

const m2: { id: number } = { id: 1, price: 2000 };    // 3) 정의하지 않은 속성

let t2: unknown = 'hi';
t2.toUpperCase();                                     // 4) unknown 은 확인 전에 못 쓴다

type A = { name: string } | null;
function f(u: A) { return u.name; }                   // 5) null 일 수도 있다
