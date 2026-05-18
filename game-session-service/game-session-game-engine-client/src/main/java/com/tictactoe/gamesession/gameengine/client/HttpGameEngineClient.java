package com.tictactoe.gamesession.gameengine.client;

import com.tictactoe.gamesession.gameengine.client.GameEngineClient;
import com.tictactoe.gamesession.gameengine.dto.BoardState;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshot;
import com.tictactoe.gamesession.gameengine.dto.GameState;
import com.tictactoe.gamesession.gameengine.dto.MakeMoveCommand;
import com.tictactoe.gamesession.gameengine.exception.GameEngineInvalidMoveException;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshotDto;
import com.tictactoe.gamesession.gameengine.dto.MakeMoveRequest;
import com.tictactoe.gamesession.gameengine.exception.GameEngineClientException;
import com.tictactoe.gamesession.gameengine.utils.GameEngineRetryClassifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class HttpGameEngineClient implements GameEngineClient {

    private static final int UNKNOWN_STATUS = -1;
    private static final String GAMES_PATH = "/games";
    private static final String CREATE_GAME_WITH_ID_PATH = GAMES_PATH + "?gameId={gameId}";
    private static final String GAME_PATH = GAMES_PATH + "/{gameId}";
    private static final String MOVE_PATH = GAME_PATH + "/move";

    private final RestTemplate restTemplate;
    private final RetryTemplate gameEngineRetryTemplate;

    @Value("${game-engine.base-url}")
    private String baseUrl;

    @Override
    public GameEngineSnapshot createGame() {
        return execute("create game", () -> toRequiredSnapshot(
                restTemplate.postForObject(baseUrl + GAMES_PATH, null, GameEngineSnapshotDto.class)));
    }

    @Override
    public GameEngineSnapshot createGame(UUID gameId) {
        return execute("create game " + gameId, () -> toRequiredSnapshot(
                restTemplate.postForObject(
                        baseUrl + CREATE_GAME_WITH_ID_PATH,
                        null,
                        GameEngineSnapshotDto.class,
                        gameId)));
    }

    @Override
    public GameEngineSnapshot getGame(UUID gameId) {
        return execute("get game " + gameId, () -> toRequiredSnapshot(
                restTemplate.getForObject(baseUrl + GAME_PATH, GameEngineSnapshotDto.class, gameId)));
    }

    @Override
    public GameEngineSnapshot makeMove(UUID gameId, MakeMoveCommand command) {
        try {
            return execute("make move for game " + gameId, () -> toRequiredSnapshot(
                    restTemplate.postForObject(
                            baseUrl + MOVE_PATH,
                            MakeMoveRequest.builder().cell(command.cell()).position(command.position()).build(),
                            GameEngineSnapshotDto.class,
                            gameId)));
        } catch (GameEngineClientException e) {
            if (e.getStatusCode() == HttpStatus.BAD_REQUEST.value()) {
                throw new GameEngineInvalidMoveException("Game engine rejected move for game " + gameId, e);
            }
            throw e;
        }
    }

    private GameEngineSnapshot execute(String operation, Supplier<GameEngineSnapshot> action) {
        try {
            return gameEngineRetryTemplate.execute(context -> {
                if (context.getRetryCount() > 0) {
                    log.warn("Retrying game-engine request: operation={}, attempt={}",
                            operation, context.getRetryCount() + 1);
                }
                return action.get();
            });
        } catch (RestClientException e) {
            throw toClientException(operation, e);
        }
    }

    private GameEngineClientException toClientException(String operation, RestClientException e) {
        int statusCode = e instanceof HttpStatusCodeException statusException
                ? statusException.getStatusCode().value()
                : UNKNOWN_STATUS;
        boolean retryable = GameEngineRetryClassifier.isRetryable(e);
        String message = "Game Engine Service request failed: " + operation;
        log.error("{}: statusCode={}, retryable={}", message, statusCode, retryable, e);
        return new GameEngineClientException(message, statusCode, retryable, e);
    }

    private GameEngineSnapshot toRequiredSnapshot(GameEngineSnapshotDto dto) {
        return toGameSnapshot(Objects.requireNonNull(dto, "Game Engine Service returned empty response"));
    }

    private GameEngineSnapshot toGameSnapshot(GameEngineSnapshotDto dto) {
        return new GameEngineSnapshot(
                new GameState(
                        dto.getGame().getId(),
                        dto.getGame().getStatus(),
                        dto.getGame().getCurrentTurn(),
                        dto.getGame().getWinner()),
                new BoardState(
                        dto.getBoard().getId(),
                        dto.getBoard().getGameId(),
                        dto.getBoard().getCells()));
    }
}
