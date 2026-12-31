# ===== 빌드용: 소스 코드 → 서버 파일 =====
# 시작할 이미지. Node.js 24가 설치된 작은 리눅스(alpine). AS build는 이 부분의 이름
FROM node:24-alpine AS build

# 이후 명령을 실행할 폴더. 없으면 새로 만듦
WORKDIR /app

# 라이브러리 목록만 먼저 복사. Spring에서 build.gradle을 먼저 넣은 것과 같은 이유
COPY package.json package-lock.json ./

# 라이브러리 설치. package-lock.json에 적힌 버전 그대로 설치함
RUN npm ci

# 자주 바뀌는 소스 코드는 아래에
COPY . .

# 빌드. public 폴더가 없으면 아래 실행용의 복사가 실패하므로 미리 만들어 둠
RUN mkdir -p public && npm run build

# ===== 실행용: 이 부분만 최종 이미지가 됨 =====
FROM node:24-alpine
WORKDIR /app

# 환경 변수의 기본값. HOSTNAME=0.0.0.0은 컨테이너 밖에서 오는 요청도 받는다는 뜻
ENV NODE_ENV=production HOSTNAME=0.0.0.0 PORT=3000

# 빌드용의 결과물 중 실행에 필요한 것만 가져옴
# standalone: 서버 / static: CSS와 JS / public: 그림 같은 파일
# standalone은 next.config.mjs에 output: "standalone"이 있어야 만들어짐
COPY --from=build /app/.next/standalone ./
COPY --from=build /app/.next/static ./.next/static
COPY --from=build /app/public ./public

# 이후 앱을 관리자(root)가 아닌 일반 사용자(node)로 실행
USER node

# 이 앱이 쓰는 포트를 알려 주는 메모. 실제로 여는 것은 docker run의 -p
EXPOSE 3000

# 컨테이너를 켤 때 실행. 서버를 시작함
CMD ["node", "server.js"]
