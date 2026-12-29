import type { ButtonHTMLAttributes } from "react";

// [shared/ui] 업무를 모르는 버튼. "수강 신청" 이라는 글자도 모른다. (글자는 쓰는 쪽이 넣는다.)
export function Button({ className = "", ...props }: ButtonHTMLAttributes<HTMLButtonElement>) {
  return (
    <button
      type="button"
      className={`rounded-md bg-blue-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:bg-gray-300 ${className}`}
      {...props}
    />
  );
}
