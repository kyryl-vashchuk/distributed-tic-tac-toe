package com.tictactoe.gamesession.rest;

import com.github.database.rider.core.api.configuration.DBUnit;
import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.spring.api.DBRider;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.tictactoe.gamesession.PostgresIntegrationTest;
import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.session.scheduler.SessionSimulationScheduler;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static net.javacrumbs.jsonunit.core.Option.IGNORING_EXTRA_FIELDS;
import static org.mockito.Mockito.when;

@DBUnit(schema = "public", caseSensitiveTableNames = true)
@DBRider
@DataSet(value = "datasets/empty.yml", cleanBefore = true)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "session.simulation.scheduler-delay=PT1H",
                "game-engine.retry.max-attempts=1",
                "game-engine.retry.backoff-ms=0"
        }
)
class SessionControllerIT extends PostgresIntegrationTest {

    static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    static WireMockServer wireMock;

    @MockitoBean
    CommonGenerator commonGenerator;

    @MockitoBean
    SessionSimulationScheduler sessionSimulationScheduler;

    @LocalServerPort
    int port;

    @BeforeAll
    static void startWireMock() {
        wireMock = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        wireMock.start();
    }

    @AfterAll
    static void stopWireMock() {
        wireMock.stop();
    }

    @DynamicPropertySource
    static void overrideGameEngineUrl(DynamicPropertyRegistry registry) {
        registry.add("game-engine.base-url", () -> "http://localhost:" + wireMock.port());
    }

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        wireMock.resetAll();
        when(commonGenerator.uuid()).thenReturn(SESSION_ID);
        when(commonGenerator.randomInt(0, 8)).thenReturn(0, 1);
        when(commonGenerator.now()).thenReturn(Instant.parse("2025-01-01T00:00:00Z"));
    }

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    void given_noExistingSession_when_createSession_then_returns201WithCreatedSession() {
        stubCreateGame();

        String actual = given()
                .contentType(ContentType.JSON)
                .when()
                .post("/sessions")
                .then()
                .statusCode(201)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("create_session.json"));
    }

    @Test
    @DataSet(value = "datasets/session_in_progress.yml", cleanBefore = true)
    void given_existingSession_when_getSession_then_returns200WithSession() {
        String actual = given()
                .when()
                .get("/sessions/{sessionId}", SESSION_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("get_session.json"));
    }

    @Test
    @DataSet(value = "datasets/session_in_progress.yml", cleanBefore = true)
    void given_existingSessions_when_getSessions_then_returns200WithSessions() {
        String actual = given()
                .when()
                .get("/sessions")
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("get_sessions.json"));
    }

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    void given_nonExistentSession_when_getSession_then_returns404() {
        String actual = given()
                .when()
                .get("/sessions/{sessionId}", UUID.randomUUID())
                .then()
                .statusCode(404)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("not_found.json"));
    }

    @Test
    @DataSet(value = "datasets/session_created.yml", cleanBefore = true)
    void given_existingCreatedSession_when_simulate_then_returns200WithInProgressSession() {
        String actual = given()
                .contentType(ContentType.JSON)
                .when()
                .post("/sessions/{sessionId}/simulate", SESSION_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("simulate.json"));
    }

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    void given_nonExistentSession_when_simulate_then_returns404() {
        String actual = given()
                .contentType(ContentType.JSON)
                .when()
                .post("/sessions/{sessionId}/simulate", UUID.randomUUID())
                .then()
                .statusCode(404)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("not_found.json"));
    }

    @Test
    @DataSet(value = "datasets/session_with_moves.yml", cleanBefore = true)
    void given_sessionWithMoves_when_getSession_then_returns200WithMoveHistory() {
        String actual = given()
                .when()
                .get("/sessions/{sessionId}", SESSION_ID)
                .then()
                .statusCode(200)
                .extract().body().asString();

        assertThatJson(actual).when(IGNORING_EXTRA_FIELDS).isEqualTo(json("get_session_with_moves.json"));
    }

    private void stubCreateGame() {
        wireMock.stubFor(post(urlEqualTo("/games?gameId=" + SESSION_ID))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "game": {
                                    "id": "%s",
                                    "status": "IN_PROGRESS",
                                    "currentTurn": "CROSS",
                                    "winner": null
                                  },
                                  "board": {
                                    "id": "%s",
                                    "gameId": "%s",
                                    "cells": "---------"
                                  }
                                }
                                """.formatted(SESSION_ID, BOARD_ID, SESSION_ID))));
    }

    private String json(String filename) {
        try (InputStream is = getClass().getResourceAsStream("/json/" + filename)) {
            return new String(Objects.requireNonNull(is).readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
