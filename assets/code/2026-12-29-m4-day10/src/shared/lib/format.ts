// [shared/lib] 업무를 모르는 작은 함수들

const won = new Intl.NumberFormat("ko-KR");

/** 70000 -> "70,000원" */
export function formatWon(amount: number): string {
  return `${won.format(amount)}원`;
}

const dateTime = new Intl.DateTimeFormat("ko-KR", { dateStyle: "short", timeStyle: "short" });

/** "2026-12-27T12:37:30Z" -> "26. 12. 27. 오후 9:37" */
export function formatDateTime(iso: string): string {
  return dateTime.format(new Date(iso));
}
