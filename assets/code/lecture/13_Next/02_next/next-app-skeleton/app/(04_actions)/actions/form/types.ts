/*
    회원가입 Server Action 의 결과(상태) 타입 (미리 제공)
    'use server' 파일(actions.ts)에서는 async 함수만 export 할 수 있으므로 타입은 따로 분리한다.
*/
export type SignupState = {
    success: boolean;
    message: string;
};
