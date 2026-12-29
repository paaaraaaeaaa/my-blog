// [shared/api] 백엔드를 부르는 도구. 업무(강좌, 수강, 결제)를 모른다. 주소와 JSON 만 안다.
// 요청 주소와 응답 타입은 호출하는 슬라이스가 정한다. 여기서는 공통 전송 방식과 오류 처리를 맡는다.

// next.config.ts 의 rewrites 가 /api/** 를 백엔드(localhost:8080)로 넘긴다.
const BASE_URL = "/api";

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
  ) {
    super(message);
    this.name = "ApiError";
  }
}

async function request<T>(method: "GET" | "POST", path: string, body?: unknown): Promise<T> {
  const response = await fetch(`${BASE_URL}${path}`, {
    method,
    headers: body === undefined ? undefined : { "Content-Type": "application/json" },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (!response.ok) {
    // 백엔드는 실패를 ProblemDetail 로 답한다. { "status": 409, "detail": "정원이 찼습니다. (정원 2명)" }
    const problem: { detail?: string } | null = await response.json().catch(() => null);
    throw new ApiError(
      response.status,
      problem?.detail ?? `백엔드가 답하지 않습니다. (${response.status}) 백엔드(localhost:8080)가 켜져 있는지 확인한다.`,
    );
  }
  return response.json() as Promise<T>;
}

export const http = {
  get: <T>(path: string) => request<T>("GET", path),
  post: <T>(path: string, body: unknown) => request<T>("POST", path, body),
};
