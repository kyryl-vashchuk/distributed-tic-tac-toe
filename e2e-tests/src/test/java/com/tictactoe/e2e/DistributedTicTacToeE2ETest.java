package com.tictactoe.e2e;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DistributedTicTacToeE2ETest {

    private static final Duration SERVICE_TIMEOUT = Duration.ofMinutes(3);
    private static final Duration POLL_INTERVAL = Duration.ofSeconds(1);
    private static final Path COMPOSE_FILE = Path.of("docker-compose.e2e.yml");

    @BeforeAll
    void startEnvironment() {
        runCompose("up", "-d", "--build");
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = 18080;
        awaitGateway();
    }

    @AfterAll
    void stopEnvironment() {
        runCompose("down", "-v", "--remove-orphans");
    }

    @Test
    void given_runningStack_when_createSession_then_sessionIsVisibleInSessionList() {
        UUID sessionId = createSession();

        List<String> sessionIds = given()
                .when()
                .get("/api/sessions")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("id", String.class);

        assertThat(sessionIds).contains(sessionId.toString());
    }

    @Test
    void given_runningStack_when_createSession_then_engineGameExistsWithSameId() {
        UUID sessionId = createSession();

        Map<String, Object> session = getSession(sessionId);
        Map<String, Object> snapshot = given()
                .when()
                .get("/api/games/{gameId}", sessionId)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("");

        Map<String, Object> game = asMap(snapshot.get("game"));
        Map<String, Object> board = asMap(snapshot.get("board"));

        assertThat(session.get("gameId")).isEqualTo(sessionId.toString());
        assertThat(game.get("id")).isEqualTo(sessionId.toString());
        assertThat(game.get("status")).isEqualTo("IN_PROGRESS");
        assertThat(board.get("gameId")).isEqualTo(sessionId.toString());
        assertThat(board.get("cells")).isEqualTo("---------");
    }

    @Test
    void given_runningStack_when_simulateSession_then_gameCompletes_withMoveHistory() {
        UUID sessionId = createSession();

        simulate(sessionId);

        Map<String, Object> session = awaitTerminalSession(sessionId);
        Map<String, Object> moveHistory = asMap(session.get("moveHistory"));
        List<Map<String, Object>> moves = asMoveList(moveHistory.get("moves"));

        assertThat(session.get("status")).isEqualTo("COMPLETED");
        assertThat(session.get("gameStatus")).isIn("WIN", "DRAWN");
        assertThat(moves).hasSizeBetween(5, 9);
        assertMoveHistory(sessionId, moves);
    }

    @Test
    void given_activeSimulation_when_simulateRequestedAgain_then_gameStillCompletesWithValidHistory() {
        UUID sessionId = createSession();

        simulate(sessionId);
        simulate(sessionId);

        Map<String, Object> session = awaitTerminalSession(sessionId);
        Map<String, Object> moveHistory = asMap(session.get("moveHistory"));
        List<Map<String, Object>> moves = asMoveList(moveHistory.get("moves"));

        assertThat(session.get("status")).isEqualTo("COMPLETED");
        assertThat(session.get("gameStatus")).isIn("WIN", "DRAWN");
        assertThat(moves).hasSizeBetween(5, 9);
        assertMoveHistory(sessionId, moves);
    }

    private void awaitGateway() {
        Awaitility.await()
                .ignoreExceptions()
                .atMost(SERVICE_TIMEOUT)
                .pollInterval(POLL_INTERVAL)
                .untilAsserted(() ->
                        given()
                                .when()
                                .get("/api/sessions")
                                .then()
                                .statusCode(200));
    }

    private UUID createSession() {
        String id = given()
                .contentType(ContentType.JSON)
                .when()
                .post("/api/sessions")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getString("id");
        return UUID.fromString(id);
    }

    private void simulate(UUID sessionId) {
        given()
                .contentType(ContentType.JSON)
                .when()
                .post("/api/sessions/{sessionId}/simulate", sessionId)
                .then()
                .statusCode(200);
    }

    private Map<String, Object> getSession(UUID sessionId) {
        return given()
                .when()
                .get("/api/sessions/{sessionId}", sessionId)
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getMap("");
    }

    private Map<String, Object> awaitTerminalSession(UUID sessionId) {
        AtomicReference<Map<String, Object>> result = new AtomicReference<>();

        Awaitility.await()
                .ignoreExceptions()
                .atMost(SERVICE_TIMEOUT)
                .pollInterval(POLL_INTERVAL)
                .untilAsserted(() -> {
                    Map<String, Object> session = given()
                            .when()
                            .get("/api/sessions/{sessionId}", sessionId)
                            .then()
                            .statusCode(200)
                            .extract()
                            .jsonPath()
                            .getMap("");
                    result.set(session);
                    assertThat(session.get("status")).isNotEqualTo("IN_PROGRESS");
                });

        return result.get();
    }

    private void assertMoveHistory(UUID sessionId, List<Map<String, Object>> moves) {
        for (int i = 0; i < moves.size(); i++) {
            Map<String, Object> move = moves.get(i);

            assertThat(move.get("id")).isNotNull();
            assertThat(move.get("moveNumber")).isEqualTo(i + 1);
            assertThat(move.get("cell")).isIn("CROSS", "NOUGHT");
            assertThat(move.get("position")).isInstanceOf(Number.class);
            assertThat(((Number) move.get("position")).intValue()).isBetween(0, 8);
        }

        List<String> moveIds = moves.stream()
                .map(move -> move.get("id").toString())
                .toList();

        assertThat(moveIds).doesNotHaveDuplicates();
        assertThat(getSession(sessionId).get("id")).isEqualTo(sessionId.toString());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object value) {
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> asMoveList(Object value) {
        return (List<Map<String, Object>>) value;
    }

    private void runCompose(String... args) {
        ProcessBuilder builder = new ProcessBuilder();
        builder.directory(COMPOSE_FILE.toAbsolutePath().getParent().toFile());
        builder.command(buildCommand(args));
        builder.redirectErrorStream(true);

        try {
            Process process = builder.start();
            String output = readOutput(process);
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IllegalStateException("docker compose " + String.join(" ", args)
                        + " failed with exit code " + exitCode + System.lineSeparator() + output);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("docker compose interrupted", e);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to run docker compose " + String.join(" ", args), e);
        }
    }

    private List<String> buildCommand(String... args) {
        java.util.ArrayList<String> command = new java.util.ArrayList<>(
                List.of("docker", "compose", "-f", COMPOSE_FILE.getFileName().toString()));
        command.addAll(List.of(args));
        return command;
    }

    private String readOutput(Process process) throws IOException {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append(System.lineSeparator());
            }
        }
        return output.toString();
    }
}
