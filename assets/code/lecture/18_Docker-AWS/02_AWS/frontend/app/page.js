"use client";

import { useEffect, useState } from "react";

// 주소를 /api/...로만 적어서 로컬과 AWS에서 같은 코드를 사용
// 로컬에서는 nginx가, AWS에서는 ALB가 /api 요청을 Spring으로 보냄
async function callApi(path, options) {
  const response = await fetch(path, options);
  if (!response.ok) {
    throw new Error(`백엔드 요청에 실패했습니다 (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}

const MAX_IMAGE_SIZE = 5 * 1024 * 1024; // Spring의 max-file-size와 같게 유지

export default function BoardPage() {
  const [posts, setPosts] = useState([]);
  const [health, setHealth] = useState(null);
  const [error, setError] = useState("");
  const [isSaving, setIsSaving] = useState(false);

  async function loadPosts() {
    setPosts(await callApi("/api/posts"));
  }

  // 오류가 나면 화면에 표시하고, 성공하면 이전 오류를 지움
  async function run(action) {
    try {
      await action();
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }

  useEffect(() => {
    run(async () => {
      setHealth(await callApi("/api/health"));
      await loadPosts();
    });
  }, []);

  async function createPost(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const formData = new FormData(form);
    if (formData.get("image").size > MAX_IMAGE_SIZE) {
      setError("이미지는 5MB까지 올릴 수 있습니다");
      return;
    }
    setIsSaving(true);
    await run(async () => {
      await callApi("/api/posts", { method: "POST", body: formData });
      form.reset();
      await loadPosts();
    });
    setIsSaving(false);
  }

  function deletePost(id) {
    return run(async () => {
      await callApi(`/api/posts/${id}`, { method: "DELETE" });
      await loadPosts();
    });
  }

  return (
    <main>
      <header>
        <h1>배포 게시판</h1>
        {health && (
          <p className="status">
            실행 환경 <strong>{health.env}</strong> · 접속 방식 <strong>{health.scheme}</strong> ·
            이미지 저장 <strong>{health.storage}</strong>
          </p>
        )}
      </header>

      {error && <p className="error" role="alert">{error}</p>}

      <form onSubmit={createPost}>
        <label>
          제목
          <input name="title" maxLength={100} required />
        </label>
        <label>
          작성자
          <input name="author" maxLength={30} required />
        </label>
        <label className="wide">
          내용
          <textarea name="content" rows={3} maxLength={1000} required />
        </label>
        <label className="wide">
          이미지 (선택, 5MB 이하)
          <input name="image" type="file" accept="image/png,image/jpeg,image/gif,image/webp" />
        </label>
        <button disabled={isSaving}>{isSaving ? "등록 중" : "등록"}</button>
      </form>

      <ul>
        {posts.map((post) => (
          <li key={post.id}>
            <h2>{post.title}</h2>
            <p className="content">{post.content}</p>
            {post.imageName && (
              <img src={`/api/images/${post.imageName}`} alt={`${post.title} 첨부 이미지`} loading="lazy" />
            )}
            <footer>
              <span>
                {post.author} · {new Date(post.createdAt).toLocaleString("ko-KR")}
              </span>
              <button onClick={() => deletePost(post.id)} aria-label={`${post.title} 삭제`}>
                삭제
              </button>
            </footer>
          </li>
        ))}
      </ul>
    </main>
  );
}
