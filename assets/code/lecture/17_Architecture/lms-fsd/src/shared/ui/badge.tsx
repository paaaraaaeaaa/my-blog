import type { ReactNode } from "react";

const TONES = {
  gray: "bg-gray-100 text-gray-700",
  blue: "bg-blue-100 text-blue-700",
  green: "bg-green-100 text-green-700",
  red: "bg-red-100 text-red-700",
} as const;

export type BadgeTone = keyof typeof TONES;

// [shared/ui] 색이 있는 작은 꼬리표. 어떤 상태에 어떤 색을 쓸지는 모른다. (entities 가 정한다.)
export function Badge({ tone, children }: { tone: BadgeTone; children: ReactNode }) {
  return <span className={`rounded-full px-2 py-0.5 text-xs font-medium ${TONES[tone]}`}>{children}</span>;
}
