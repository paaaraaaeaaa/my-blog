import { MyEnrollmentList } from "@/widgets/my-enrollment-list";

// [_pages/my-enrollments] 내 수강 화면 (/my/enrollments)
export function MyEnrollmentsPage() {
  return (
    <section className="flex flex-col gap-4">
      <header>
        <h1 className="text-2xl font-bold">내 수강</h1>
        <p className="text-sm text-gray-600">
          결제가 완료되면 수강이 승인됩니다. 모의 결제 한도인 100만 원을 초과하면 수강이 거부되고 자리가 반환됩니다.
        </p>
      </header>
      <MyEnrollmentList />
    </section>
  );
}
