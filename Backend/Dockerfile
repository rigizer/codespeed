# 빌드: docker compose build (서비스별 이미지는 target으로 구분)
FROM eclipse-temurin:25-jdk-noble AS build
# 시간 계산 테스트가 한국 시간을 기준으로 함
ENV TZ=Asia/Seoul
WORKDIR /workspace
COPY gradlew build.gradle settings.gradle ./
COPY gradle gradle
RUN sh ./gradlew --version --no-daemon
COPY cs-common cs-common
COPY cs-app-api cs-app-api
COPY cs-app-batch cs-app-batch
RUN sh ./gradlew --no-daemon :cs-app-api:bootJar :cs-app-batch:bootJar

FROM eclipse-temurin:25-jre-noble AS runtime
RUN useradd --system --uid 10001 --no-create-home app \
    && mkdir /app && chown app /app
# 로그(backup/log)와 임시 음성 파일을 작업 폴더에 쓴다.
WORKDIR /app
USER app
ENTRYPOINT ["java", "-Duser.timezone=Asia/Seoul", "-jar", "app.jar"]

FROM runtime AS api
COPY --from=build /workspace/cs-app-api/build/libs/*.jar app.jar
EXPOSE 8081

FROM runtime AS batch
COPY --from=build /workspace/cs-app-batch/build/libs/*.jar app.jar
EXPOSE 8082
