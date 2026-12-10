/*
    회원 타입 (03. 데이터 페칭 챕터에서 사용)
    테스트용 API : https://jsonplaceholder.typicode.com/users

    API 응답 전체가 아니라 "화면에서 사용하는 속성만" 타입으로 정의해도 된다.
*/
export type User = {
    id: number;
    name: string;
    email: string;
    phone: string;
    address: {
        city: string;
    };
};
