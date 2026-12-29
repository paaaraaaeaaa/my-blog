// 로그인 흉내 : 수업에는 로그인이 없어서 수강생 1 로 고정한다.
// 실제 서비스는 로그인 정보(토큰)에서 꺼낸다. 백엔드도 그렇다. (ApplyEnrollmentRequest 의 주석)
export const CURRENT_STUDENT_ID = 1;
