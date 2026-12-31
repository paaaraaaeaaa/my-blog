import "./globals.css";

export const metadata = {
  title: "배포 게시판",
  description: "Docker와 AWS 배포 수업용 게시판",
};

export default function RootLayout({ children }) {
  return (
    <html lang="ko">
      <body>{children}</body>
    </html>
  );
}
