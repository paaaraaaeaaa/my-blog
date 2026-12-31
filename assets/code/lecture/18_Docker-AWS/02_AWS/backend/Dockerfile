# ===== 빌드용: 소스 코드 → jar =====
# 시작할 이미지. Java 21(JDK)이 설치된 리눅스. AS build는 이 부분의 이름
FROM eclipse-temurin:21-jdk AS build

# 이후 명령을 실행할 폴더. 없으면 새로 만듦
WORKDIR /app

# 빌드 설정 파일만 먼저 복사. 잘 바뀌지 않는 것을 위에 두어야 캐시를 다시 쓸 수 있음
COPY gradlew build.gradle settings.gradle ./
COPY gradle ./gradle

# Windows에서 저장한 파일의 줄바꿈(CRLF)을 리눅스용으로 바꾸고, 실행 권한을 줌
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

# Gradle을 내려받고 라이브러리 목록을 확인. 위의 설정 파일이 바뀔 때만 다시 실행됨
RUN ./gradlew dependencies --no-daemon

# 자주 바뀌는 소스 코드는 아래에. 소스만 고치면 여기부터 다시 실행됨
COPY src ./src

# 라이브러리 파일을 받고, 소스 코드를 실행 파일(jar)로 만듦
RUN ./gradlew bootJar --no-daemon

# ===== 실행용: 이 부분만 최종 이미지가 됨 =====
# 실행만 할 수 있는 JRE로 새로 시작. JDK보다 작음
FROM eclipse-temurin:21-jre
WORKDIR /app

# 내 PC가 아니라 위의 빌드용(build)에서 만든 jar만 가져옴
COPY --from=build /app/build/libs/*.jar app.jar

# 첨부한 사진을 저장할 폴더. 2일차에는 여기 대신 S3(AWS의 파일 저장소)에 저장
# /app은 관리자(root)가 만든 폴더라 일반 사용자는 그 안에 폴더를 만들 수 없음. 그래서 USER보다 먼저 만들고 주인을 1000번으로 바꿈
RUN mkdir uploads && chown 1000 uploads

# 이후 앱을 관리자(root, 0번)가 아닌 일반 사용자(1000번)로 실행. 공격당해도 피해가 작음
USER 1000

# 이 앱이 쓰는 포트를 알려 주는 메모. 실제로 여는 것은 docker run의 -p
EXPOSE 8080

# 컨테이너를 켤 때 실행. 앱을 시작함
CMD ["java", "-jar", "app.jar"]
