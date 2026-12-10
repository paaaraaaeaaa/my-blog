/*
    게시글 목록 - /routing/posts
    각 게시글 제목을 클릭하면 동적 라우트(/routing/posts/게시글번호)로 이동한다.
*/
import Link from 'next/link';
import { posts } from '@/lib/posts';

export default function PostListPage() {
    return (
        <>
            <h2>게시글 목록</h2>
            <ul>
                {/* TODO 1: posts.map 으로 게시글 제목을 출력하고, Link 로 /routing/posts/{id} 에 연결하자. */}
                {posts.map((post) => (
                    <li key={post.id}>
                        <Link href={`/routing/posts/${post.id}`}>
                            {post.id}번. {post.title}, 저자 : {post.author}
                        </Link>
                    </li>
                ))}
            </ul>
        </>
    );
}
