FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY gradlew build.gradle.kts settings.gradle.kts ./
COPY gradle gradle
RUN --mount=type=cache,target=/root/.gradle,sharing=locked \
    sed -i 's/\r$//' gradlew && sh gradlew dependencies --no-daemon --parallel
COPY src src
RUN --mount=type=cache,target=/root/.gradle,sharing=locked \
    sh gradlew bootJar --no-daemon --parallel

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
