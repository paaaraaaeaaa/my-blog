/*
    회원 카드 (React 수업 06_fetch.jsx 의 UserCard 에 타입만 추가)

    'use client' 가 없는 컴포넌트는
    - 서버 컴포넌트에서 import 하면   -> 서버 컴포넌트로 동작 (/fetching)
    - 클라이언트 컴포넌트에서 import 하면 -> 클라이언트 컴포넌트로 동작 (/fetching/csr)
    훅이나 서버 전용 기능을 쓰지 않는 단순한 컴포넌트는 양쪽에서 함께 쓸 수 있다.
*/
import type { User } from '@/lib/users';

type Props = {
    user: User;
};

export default function UserCard({ user }: Props) {
    return (
        <div className="card">
            <h4>{user.name}</h4>
            <p>
                email: {user.email}
                <br />
                phone: {user.phone}
                <br />
                city: {user.address.city}
            </p>
        </div>
    );
}
