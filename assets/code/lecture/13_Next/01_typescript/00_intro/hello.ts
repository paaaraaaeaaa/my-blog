/*
    TypeScript 란?
    - JavaScript 에 "타입" 문법을 추가한 언어이다.
    - 브라우저와 node.js 는 해당 언어를 이해하지 못하기 때문에 tsc(typescript compiler) 를 통해서 TS -> JS 로 번역 후 사용하게 된다.

    왜 사용하는가?
    - JS 는 "동적타입" 언어이다. (변수에 어떤 자료형이든 들어갈 수 있다.)
    - TS 는 "정적타입" 언어이다. (변수에 지정한 자료형만 들어갈 수 있다.)
    - Java 처럼 변수/매개변수/반환값의 타입을 미리 정의한다.
    - 따라서 실행하기 전 컴파일 시점에서 오류를 발생시킬 수 ㅣㅇㅆ으며 협업 시 다른 사람이 작성한 코드의 문맥을 이해하기 쉬워진다.
*/

function js(a: any, b: any) {
    return a + b;
}

console.log('js 방식의 문제 :' , js(10, '20'))

// 변수 : 자료형
// func 함수명() : 반환타입 {}
function ts(a: number, b: number) : number {
    return a + b;
}

// typescript 는 컴파일 시점에 자료형 검사를 실행하여 오류를 발생시킨다.
// console.log('ts 의 장점 : ', ts(10, '20'));
console.log('ts 의 장점 : ', ts(10, 20));