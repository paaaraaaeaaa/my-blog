import { CourseCatalog } from "@/widgets/course-catalog";

// [_pages/courses] 강좌 목록 화면 (/courses). 이 화면의 제목과 안내 문구는 페이지가 소유한다.
// 서버 라우트에서 이 페이지를 렌더링하고, useQuery를 쓰는 CourseCatalog에서 클라이언트 경계를 연다.
export function CoursesPage() {
  return (
    <section className="flex flex-col gap-4">
      <header>
        <h1 className="text-2xl font-bold">강좌 목록</h1>
        <p className="text-sm text-gray-600">강좌를 신청한 뒤 내 수강에서 결제하세요. 정원이 찬 강좌는 신청할 수 없습니다.</p>
      </header>
      <CourseCatalog />
    </section>
  );
}
