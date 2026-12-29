"use client";

import { useState, type ReactNode } from "react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";

// [_app/layout] 앱 전체가 함께 쓰는 서버 데이터 캐시(QueryClient). 앱에 하나만 둔다.
// useState 로 만든다 : 화면이 다시 그려져도 캐시가 새로 만들어지지 않게 한다.
export function QueryProvider({ children }: { children: ReactNode }) {
  const [queryClient] = useState(() => new QueryClient());
  return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
}
