/*
    intersection (&)

    A & B : "A 이면서 동시에 B" 인 타입을 의미한다.
    - 여러 타입을 하나로 합쳐서, 모든 타입의 속성을 전부 가진 새로운 타입을 만들 때 사용된다.
*/

type Person = {
    name : string,
    age : number
}

type Student = {
    school : string,
    salary : number
}

type StudentPerson =  Person & Student;

const sp : StudentPerson = {name : "김예린", age : 23, school : "을지대", salary : 300000};