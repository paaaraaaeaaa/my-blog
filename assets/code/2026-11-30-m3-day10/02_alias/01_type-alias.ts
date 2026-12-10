/*
    문제사항
    - 객체의 타입을 매번 작성을 하게 된다면 생기는 문제
    - 같은 구조를 여러 곳에서 사용할 때 반복 작성
    - 구조가 변경되면 모든 곳을 찾아서 수정해야 한다.
*/

type User = {
    id : number,
    name : string, 
    age : number
}

/*
    여러 곳에서 사용될 수 있는 구조를 미리 type 으로 선언을 해둔 뒤 사용되는 변수에 별칭으로 타입 주석을 작성한다. 
    == Java 에서의 DTO 같은 역할
*/

const user1 : User = {id : 1, name : 'paraea', age : 20};

const user2 : User = {id : 2, name : 'yerin', age : 23};