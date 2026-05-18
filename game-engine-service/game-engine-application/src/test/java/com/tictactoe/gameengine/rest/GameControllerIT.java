package com.tictactoe.gameengine.rest;

import com.github.database.rider.core.api.configuration.DBUnit;
import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.spring.api.DBRider;
import com.tictactoe.gameengine.PostgresIntegrationTest;
import com.tictactoe.gameengine.common.utils.CommonGenerator;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static net.javacrumbs.jsonunit.core.Option.IGNORING_EXTRA_FIELDS;
import static org.mockito.Mockito.when;

@DBUnit(schema = "public", caseSensitiveTableNames = true)
@DBRider
@DataSet(value = "datasets/empty.yml", cleanBefore = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GameControllerIT extends PostgresIntegrationTest {

    static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @MockitoBean
    CommonGenerator commonGenerator;

    @LocalServerPort
    int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        when(commonGenerator.uuid()).thenReturn(GAME_ID, BOARD_ID);
    }

    @Test
    void given_noExistingGame_when_createGame_then_returns201WithInProgressGame() {
        String actual = given()
                .contentType(ContentType.JSON)
                .when()
                .post("/games")
                .then()
                .statusCode(201)
                .extract().body().asString();

        assertThatJson(actual).isEqualTo(json("create_game.json"));
    }

    @Test
    void given_gameIdParam_when_createGame_then_returns201WithProvidedGameId() {
        when(commonGenerator.uuid()).thenReturn(BOARD_ID);

        String actual = given()
                .contentType(ContentType.JSON)
                .queryParam("gameId", GAME_ID)
                .when()
                .post("/games")
                .then()
                .statusCode(201)
                .extract().body().asString();

        assertThatJson(actual).isEqualTo(json("create_game.json"));
    }

    @Test
    void given_existingGame_when_getGame_then_returns200WithGame() {
        createGameAndReturnId();

        String actual = given()
                .when()
                .get("/games/{gameId}", GAME_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).isEqualTo(json("create_game.json"));
    }

    @Test
    void given_nonExistentGameId_when_getGame_then_returns404() {
        String actual = given()
                .when()
                .get("/games/{gameId}", UUID.randomUUID())
                .then()
                .statusCode(404)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("not_found.json"));
    }

    @Test
    void given_newGame_when_crossMovesAtCenter_then_returns200WithCrossAtCenter() {
        createGameAndReturnId();

        String actual = given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", "CROSS", "position", 4))
                .when()
                .post("/games/{gameId}/move", GAME_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).isEqualTo(json("make_move_cross.json"));
    }

    @Test
    void given_crossMovedAtCenter_when_noughtMovesAtCorner_then_returns200WithBothSymbols() {
        createGameAndReturnId();
        makeMove(GAME_ID, "CROSS", 4);

        String actual = given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", "NOUGHT", "position", 0))
                .when()
                .post("/games/{gameId}/move", GAME_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).isEqualTo(json("make_move_nought.json"));
    }

    @Test
    void given_nonExistentGameId_when_makeMove_then_returns404() {
        String actual = given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", "CROSS", "position", 0))
                .when()
                .post("/games/{gameId}/move", UUID.randomUUID())
                .then()
                .statusCode(404)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("not_found.json"));
    }

    @Test
    void given_newGame_when_makeMoveWithNullCell_then_returns400() {
        createGameAndReturnId();

        String actual = given()
                .contentType(ContentType.JSON)
                .body("{\"position\": 0}")
                .when()
                .post("/games/{gameId}/move", GAME_ID)
                .then()
                .statusCode(400)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("invalid_move.json"));
    }

    @Test
    void given_newGame_when_noughtMovesOnCrossTurn_then_returns400() {
        createGameAndReturnId();

        String actual = given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", "NOUGHT", "position", 0))
                .when()
                .post("/games/{gameId}/move", GAME_ID)
                .then()
                .statusCode(400)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("invalid_move.json"));
    }

    @Test
    void given_occupiedCell_when_makeMove_then_returns400() {
        createGameAndReturnId();
        makeMove(GAME_ID, "CROSS", 0);

        String actual = given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", "NOUGHT", "position", 0))
                .when()
                .post("/games/{gameId}/move", GAME_ID)
                .then()
                .statusCode(400)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("invalid_move.json"));
    }

    @Test
    void given_winningSequence_when_crossCompletesMainDiagonal_then_returns200WithWin() {
        createGameAndReturnId();
        makeMove(GAME_ID, "CROSS", 0);
        makeMove(GAME_ID, "NOUGHT", 1);
        makeMove(GAME_ID, "CROSS", 4);
        makeMove(GAME_ID, "NOUGHT", 3);

        String actual = given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", "CROSS", "position", 8))
                .when()
                .post("/games/{gameId}/move", GAME_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).isEqualTo(json("win.json"));
    }

    @Test
    void given_drawSequence_when_lastMoveCompletesBoard_then_returns200WithDraw() {
        createGameAndReturnId();
        makeMove(GAME_ID, "CROSS", 0);
        makeMove(GAME_ID, "NOUGHT", 2);
        makeMove(GAME_ID, "CROSS", 5);
        makeMove(GAME_ID, "NOUGHT", 3);
        makeMove(GAME_ID, "CROSS", 1);
        makeMove(GAME_ID, "NOUGHT", 4);
        makeMove(GAME_ID, "CROSS", 8);
        makeMove(GAME_ID, "NOUGHT", 7);

        String actual = given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", "CROSS", "position", 6))
                .when()
                .post("/games/{gameId}/move", GAME_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).isEqualTo(json("draw.json"));
    }

    private void createGameAndReturnId() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .post("/games")
                .then()
                .statusCode(201);
    }

    private void makeMove(UUID gameId, String cell, int position) {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("cell", cell, "position", position))
                .when()
                .post("/games/{gameId}/move", gameId)
                .then()
                .statusCode(200);
    }

    private String json(String filename) {
        try (InputStream is = getClass().getResourceAsStream("/json/" + filename)) {
            return new String(Objects.requireNonNull(is).readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
