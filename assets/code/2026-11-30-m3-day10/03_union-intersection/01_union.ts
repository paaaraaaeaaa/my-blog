/*
    union : 합치기 (|)
    A | B : "A 이거나 B" 인 타입을 허용한다.
*/

let id : string | number | boolean
id = 1;
id = 'user01';
id = true;

// 많이 쓰이는 구조 : null 과 union
// 값이 없을 수도 있는 경우에 사용된다.

type User = {id : number, name : string};

// 로그인이 되어있으면 user.name 으로 사용자 이름을 출력
// 로그인이 안 되어 있으면 로그인이 필요합니다 출력
function printUserName(user : User | null) : void {
    if(user === null) {
        console.log('로그인 하세요');
        return;
    }
    console.log(`${user.name}님 환영합니다`);
}

let loginUser : User | null = null;
printUserName(loginUser);
loginUser = {id : 1, name : 'paraea'};
printUserName(loginUser);