FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

COPY game-engine-common/build.gradle             game-engine-common/
COPY game-engine-board-base/build.gradle         game-engine-board-base/
COPY game-engine-game-base/build.gradle          game-engine-game-base/
COPY game-engine-dao-common/build.gradle         game-engine-dao-common/
COPY game-engine-board-dao/build.gradle          game-engine-board-dao/
COPY game-engine-game-dao/build.gradle           game-engine-game-dao/
COPY game-engine-rest/build.gradle               game-engine-rest/
COPY game-engine-application/build.gradle        game-engine-application/

RUN chmod +x gradlew && ./gradlew dependencies --no-daemon

COPY game-engine-common/src             game-engine-common/src
COPY game-engine-board-base/src         game-engine-board-base/src
COPY game-engine-game-base/src          game-engine-game-base/src
COPY game-engine-dao-common/src         game-engine-dao-common/src
COPY game-engine-board-dao/src          game-engine-board-dao/src
COPY game-engine-game-dao/src           game-engine-game-dao/src
COPY game-engine-rest/src               game-engine-rest/src
COPY game-engine-application/src        game-engine-application/src

RUN ./gradlew :game-engine-application:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=build /workspace/game-engine-application/build/libs/*.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
