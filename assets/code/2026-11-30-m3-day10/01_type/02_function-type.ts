/*
    기본 구조
    function 함수명(매개변수 : 타입) : 함수 반환타입 {}
*/

function add(a : number, b : number) : string {
    return "a + b 의 결과 : " + (a + b);
}

console.log(add(10, 20));

const multiply = (a : number, b : number) : void => console.log(a * b);
multiply(10, 20);