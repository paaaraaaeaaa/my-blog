import { defineConfig } from "steiger";
import fsd from "@feature-sliced/steiger-plugin";

// FSD 규칙 검사 : npm run fsd
// 레이어 사이의 import 방향(아래로만), 슬라이스의 공개 API(index.ts)를 거치는지 검사한다. (백엔드의 ArchitectureTest 와 같은 역할)
export default defineConfig([
  ...fsd.configs.recommended,
  {
    rules: {
      // [수업용] "한 곳에서만 쓰는 슬라이스는 쓰는 곳에 합쳐라" 는 규칙을 끈다.
      // 작은 예제라 위젯과 기능을 한 화면에서만 쓴다. 그래도 레이어마다 예를 보여 주려고 나눴다.
      // FSD 2.1에서는 페이지에 먼저 두고 공유할 책임이 분명해지면 추출을 검토한다.
      // 켜 보기 : 아래 줄을 지우고 npm run fsd
      "fsd/insignificant-slice": "off",
    },
  },
]);
