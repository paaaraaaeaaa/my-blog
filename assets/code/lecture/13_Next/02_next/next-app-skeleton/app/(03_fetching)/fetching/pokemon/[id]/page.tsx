/*
    종합 : 포켓몬 도감 (React 수업 07_pokemon.jsx 를 Next.js 로)
    https://pokeapi.co/api/v2/pokemon/1  ->  1번 포켓몬 정보

    React 버전과 비교
    | React (07_pokemon.jsx)                         | Next.js (이 파일)                                   |
    |------------------------------------------------|-----------------------------------------------------|
    | const [id, setId] = useState(1)                | URL 이 상태이다. /fetching/pokemon/[id]  (01 챕터)   |
    | useEffect(() => { fetch... }, [id])            | 서버 컴포넌트에서 await fetch  (02, 03 챕터)         |
    | 이전 / 다음 버튼 onClick -> setId               | Link 로 주소 이동                                   |
    | ignore 플래그로 이전 요청 결과 무시             | 필요 없다. (서버에서 완성된 화면만 전달)             |
    | 새로고침하면 다시 1번부터                       | 주소가 남아 있으므로 그대로 / 링크 공유 가능         |

    Pokemon 타입과 PokemonCard 는 미리 제공한다. 페이지 컴포넌트(PokemonPage)만 같이 작성한다.
*/
import Link from 'next/link';
import { notFound } from 'next/navigation';

// API 응답 중 화면에 사용하는 속성만 타입으로 정의한다.
type Pokemon = {
    id: number;
    name: string;
    height: number;
    weight: number;
    sprites: {
        front_default: string;
    };
    types: {
        type: {
            name: string;
        };
    }[];
};

type Props = {
    params: Promise<{ id: string }>;
};

function PokemonCard({ pokemon }: { pokemon: Pokemon }) {
    return (
        <div>
            <h2>{pokemon.name}</h2>
            <img src={pokemon.sprites.front_default} alt={pokemon.name} width={192} height={192} />
            <p>
                키: {pokemon.height / 10}m / 몸무게: {pokemon.weight / 10}kg
            </p>
            <p>
                타입:{' '}
                {pokemon.types.map((t) => (
                    <span key={t.type.name}>{t.type.name} </span>
                ))}
            </p>
        </div>
    );
}

export default async function PokemonPage({ params }: Props) {
    // TODO 1: params 에서 id 를 꺼내 포켓몬 정보를 요청하자. 없는 번호(404)면 notFound() 를 호출한다.

    return (
        <>
            <h1>포켓몬 도감</h1>

            {/* TODO 2: 이전 / 다음은 버튼 + state 가 아니라 주소 이동(Link)으로 처리하자. */}

            {/* TODO 1 을 작성한 뒤 아래 주석을 해제하자. */}
            {/* <PokemonCard pokemon={pokemon} /> */}
        </>
    );
}
