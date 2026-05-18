package com.tictactoe.gamesession.gameengine.client;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.gameengine.config.GameEngineClientConfig;
import com.tictactoe.gamesession.gameengine.dto.BoardStateDto;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshotDto;
import com.tictactoe.gamesession.gameengine.dto.GameStateDto;
import com.tictactoe.gamesession.gameengine.exception.GameEngineClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class HttpGameEngineClientTest {

    private static final String BASE_URL = "http://engine";
    private static final String CREATE_GAME_URL = BASE_URL + "/games";
    private static final String CREATE_GAME_WITH_ID_URL = CREATE_GAME_URL + "?gameId={gameId}";
    private static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Mock
    RestTemplate restTemplate;

    HttpGameEngineClient client;

    @BeforeEach
    void setUp() {
        RetryTemplate retryTemplate = new GameEngineClientConfig().gameEngineRetryTemplate(3, 0);
        client = new HttpGameEngineClient(restTemplate, retryTemplate);
        ReflectionTestUtils.setField(client, "baseUrl", BASE_URL);
    }

    @Test
    void given_resourceAccessFailure_when_createGame_then_retriesRequest() {
        given(restTemplate.postForObject(CREATE_GAME_URL, null, GameEngineSnapshotDto.class))
                .willThrow(new ResourceAccessException("connection refused"))
                .willThrow(new ResourceAccessException("connection refused"))
                .willReturn(snapshot());

        client.createGame();

        verify(restTemplate, times(3)).postForObject(CREATE_GAME_URL, null, GameEngineSnapshotDto.class);
    }

    @Test
    void given_gameId_when_createGame_then_postsToCreateGameUrlWithGameIdParam() {
        given(restTemplate.postForObject(CREATE_GAME_WITH_ID_URL, null, GameEngineSnapshotDto.class, GAME_ID))
                .willReturn(snapshot());

        client.createGame(GAME_ID);

        verify(restTemplate).postForObject(CREATE_GAME_WITH_ID_URL, null, GameEngineSnapshotDto.class, GAME_ID);
    }

    @Test
    void given_badRequest_when_createGame_then_doesNotRetryRequest() {
        HttpClientErrorException badRequest = HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8);
        given(restTemplate.postForObject(eq(CREATE_GAME_URL), isNull(), eq(GameEngineSnapshotDto.class)))
                .willThrow(badRequest);

        assertThatThrownBy(() -> client.createGame())
                .isInstanceOf(GameEngineClientException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.BAD_REQUEST.value())
                .hasFieldOrPropertyWithValue("retryable", false);

        verify(restTemplate).postForObject(CREATE_GAME_URL, null, GameEngineSnapshotDto.class);
    }

    private GameEngineSnapshotDto snapshot() {
        GameStateDto game = new GameStateDto();
        game.setId(GAME_ID);
        game.setStatus(GameStatus.IN_PROGRESS);
        game.setCurrentTurn(CellSymbol.CROSS);

        BoardStateDto board = new BoardStateDto();
        board.setId(BOARD_ID);
        board.setGameId(GAME_ID);
        board.setCells("---------");

        GameEngineSnapshotDto snapshot = new GameEngineSnapshotDto();
        snapshot.setGame(game);
        snapshot.setBoard(board);
        return snapshot;
    }
}
