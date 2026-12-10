/*
    좋아요 버튼 - 클라이언트 컴포넌트
    페이지 전체가 아니라 "클릭이 필요한 버튼만" 클라이언트 컴포넌트로 분리한 예시이다.
    서버 컴포넌트에게서 초기값(initialLikes)을 props 로 전달받는다.
*/
'use client';

import { useState } from 'react';

type Props = {
    initialLikes: number;
};

export default function LikeButton({ initialLikes }: Props) {
    const [likes, setLikes] = useState(initialLikes);
    const [liked, setLiked] = useState(false);

    const onClickHandler = () => {
        setLikes((prev) => (liked ? prev - 1 : prev + 1));
        setLiked((prev) => !prev);
    };

    return (
        <button className="client" onClick={onClickHandler}>
            {liked ? '❤️' : '🤍'} {likes}
        </button>
    );
}
