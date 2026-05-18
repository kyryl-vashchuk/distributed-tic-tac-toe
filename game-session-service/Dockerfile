FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

COPY game-session-common/build.gradle            game-session-common/
COPY game-session-session-base/build.gradle      game-session-session-base/
COPY game-session-move-record-base/build.gradle  game-session-move-record-base/
COPY game-session-processing-state-base/build.gradle game-session-processing-state-base/
COPY game-session-dao-common/build.gradle        game-session-dao-common/
COPY game-session-session-dao/build.gradle       game-session-session-dao/
COPY game-session-move-record-dao/build.gradle   game-session-move-record-dao/
COPY game-session-processing-state-dao/build.gradle game-session-processing-state-dao/
COPY game-session-game-engine-client/build.gradle game-session-game-engine-client/
COPY game-session-rest/build.gradle              game-session-rest/
COPY game-session-application/build.gradle       game-session-application/

RUN chmod +x gradlew && ./gradlew dependencies --no-daemon

COPY game-session-common/src            game-session-common/src
COPY game-session-session-base/src      game-session-session-base/src
COPY game-session-move-record-base/src  game-session-move-record-base/src
COPY game-session-processing-state-base/src game-session-processing-state-base/src
COPY game-session-dao-common/src        game-session-dao-common/src
COPY game-session-session-dao/src       game-session-session-dao/src
COPY game-session-move-record-dao/src   game-session-move-record-dao/src
COPY game-session-processing-state-dao/src game-session-processing-state-dao/src
COPY game-session-game-engine-client/src game-session-game-engine-client/src
COPY game-session-rest/src              game-session-rest/src
COPY game-session-application/src       game-session-application/src

RUN ./gradlew :game-session-application:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=build /workspace/game-session-application/build/libs/*.jar app.jar
RUN chown appuser:appgroup app.jar
USER appuser
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
