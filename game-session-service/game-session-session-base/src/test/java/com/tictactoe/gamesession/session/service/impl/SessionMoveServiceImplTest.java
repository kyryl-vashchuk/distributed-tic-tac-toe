package com.tictactoe.gamesession.session.service.impl;

import com.tictactoe.gamesession.gameengine.client.GameEngineClient;
import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.gameengine.dto.BoardState;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshot;
import com.tictactoe.gamesession.gameengine.dto.GameState;
import com.tictactoe.gamesession.gameengine.dto.MakeMoveCommand;
import com.tictactoe.gamesession.gameengine.exception.GameEngineInvalidMoveException;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.session.model.SessionStatus;
import com.tictactoe.gamesession.session.repository.SessionRepository;
import com.tictactoe.gamesession.session.service.GameMoveSelector;
import com.tictactoe.gamesession.moverecord.service.MoveRecordService;
import com.tictactoe.gamesession.processingstate.service.SessionProcessingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static com.tictactoe.gamesession.common.model.CellSymbol.CROSS;
import static com.tictactoe.gamesession.common.model.CellSymbol.NOUGHT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SessionMoveServiceImplTest {

    static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    @Mock
    GameMoveSelector gameMoveSelector;
    @Mock
    GameEngineClient gameEngineClient;
    @Mock
    SessionRepository sessionRepository;
    @Mock
    MoveRecordService moveRecordService;
    @Mock
    SessionProcessingService processingService;
    @Mock
    ApplicationEventPublisher eventPublisher;
    @InjectMocks
    SessionMoveServiceImpl service;

    @Test
    void given_nextMoveAvailable_when_executeNextMove_then_executesSelectedMove() {
        GameSession session = session(CROSS, "---------");
        GameEngineSnapshot snapshot = snapshot(GameStatus.IN_PROGRESS, NOUGHT, null, "----X----");
        given(sessionRepository.findById(SESSION_ID)).willReturn(Optional.of(session));
        given(sessionRepository.update(session)).willReturn(session);
        given(gameMoveSelector.nextMove("---------", CROSS)).willReturn(Optional.of(4));
        given(gameEngineClient.makeMove(GAME_ID, new MakeMoveCommand(CROSS, 4))).willReturn(snapshot);

        service.executeNextMove(SESSION_ID);

        assertThat(session.getBoardCells()).isEqualTo("----X----");
        verify(moveRecordService).recordMove(
                SESSION_ID, GAME_ID, "Player X", CROSS, 4,
                "---------", GameStatus.IN_PROGRESS, "----X----");
        verify(processingService).scheduleNextMove(SESSION_ID);
        verify(gameEngineClient).makeMove(GAME_ID, new MakeMoveCommand(CROSS, 4));
    }

    @Test
    void given_noMoveAvailable_when_executeNextMove_then_returnsEmpty() {
        GameSession session = session(CROSS, "XXOOXXOOX");
        given(sessionRepository.findById(SESSION_ID)).willReturn(Optional.of(session));
        given(sessionRepository.update(session)).willReturn(session);
        given(gameMoveSelector.nextMove("XXOOXXOOX", CROSS)).willReturn(Optional.empty());

        service.executeNextMove(SESSION_ID);

        assertThat(session.getStatus()).isEqualTo(SessionStatus.COMPLETED);
        verify(processingService).complete(SESSION_ID);
    }

    @Test
    void given_recoveredActiveState_when_executeNextMove_then_recalculatesMoveFromRecoveredSnapshot() {
        GameSession session = session(CROSS, "---------");
        GameEngineSnapshot recoveredSnapshot = snapshot(GameStatus.IN_PROGRESS, NOUGHT, null, "X--------");
        GameEngineSnapshot recalculatedSnapshot = snapshot(GameStatus.IN_PROGRESS, CROSS, null, "X-------O");
        GameEngineInvalidMoveException invalidMove = invalidMoveException();
        given(sessionRepository.findById(SESSION_ID)).willReturn(Optional.of(session));
        given(sessionRepository.update(session)).willReturn(session);
        given(gameMoveSelector.nextMove("---------", CROSS)).willReturn(Optional.of(4));
        given(gameMoveSelector.nextMove("X--------", NOUGHT)).willReturn(Optional.of(8));
        given(gameEngineClient.makeMove(GAME_ID, new MakeMoveCommand(CROSS, 4))).willThrow(invalidMove);
        given(gameEngineClient.getGame(GAME_ID)).willReturn(recoveredSnapshot);
        given(gameEngineClient.makeMove(GAME_ID, new MakeMoveCommand(NOUGHT, 8))).willReturn(recalculatedSnapshot);

        service.executeNextMove(SESSION_ID);

        verify(moveRecordService).recordMove(
                SESSION_ID, GAME_ID, "Player O", NOUGHT, 8,
                "X--------", GameStatus.IN_PROGRESS, "X-------O");
        verify(gameEngineClient).makeMove(GAME_ID, new MakeMoveCommand(CROSS, 4));
        verify(gameEngineClient).makeMove(GAME_ID, new MakeMoveCommand(NOUGHT, 8));
    }

    @Test
    void given_recoveredTerminalState_when_executeNextMove_then_completesSession() {
        GameSession session = session(CROSS, "XXOOOXXO-");
        GameEngineSnapshot recoveredSnapshot = snapshot(GameStatus.DRAWN, null, null, "XXOOOXXOX");
        GameEngineInvalidMoveException invalidMove = invalidMoveException();
        given(sessionRepository.findById(SESSION_ID)).willReturn(Optional.of(session));
        given(sessionRepository.update(session)).willReturn(session);
        given(gameMoveSelector.nextMove("XXOOOXXO-", CROSS)).willReturn(Optional.of(8));
        given(gameEngineClient.makeMove(GAME_ID, new MakeMoveCommand(CROSS, 8))).willThrow(invalidMove);
        given(gameEngineClient.getGame(GAME_ID)).willReturn(recoveredSnapshot);

        service.executeNextMove(SESSION_ID);

        assertThat(session.getStatus()).isEqualTo(SessionStatus.COMPLETED);
        assertThat(session.getGameStatus()).isEqualTo(GameStatus.DRAWN);
        verify(processingService).complete(SESSION_ID);
        verify(gameEngineClient, times(1)).makeMove(GAME_ID, new MakeMoveCommand(CROSS, 8));
    }

    @Test
    void given_recoveredStateUnchanged_when_executeNextMove_then_propagatesFailureForSchedulerRetry() {
        GameSession session = session(CROSS, "---------");
        GameEngineInvalidMoveException invalidMove = invalidMoveException();
        given(sessionRepository.findById(SESSION_ID)).willReturn(Optional.of(session));
        given(gameMoveSelector.nextMove("---------", CROSS)).willReturn(Optional.of(4));
        given(gameEngineClient.makeMove(GAME_ID, new MakeMoveCommand(CROSS, 4))).willThrow(invalidMove);
        given(gameEngineClient.getGame(GAME_ID))
                .willReturn(snapshot(GameStatus.IN_PROGRESS, CROSS, null, "---------"));

        assertThatThrownBy(() -> service.executeNextMove(SESSION_ID))
                .isSameAs(invalidMove);

        assertThat(session.getStatus()).isEqualTo(SessionStatus.IN_PROGRESS);
        verify(sessionRepository, never()).update(session);
        verify(processingService, never()).complete(SESSION_ID);
    }

    private GameEngineInvalidMoveException invalidMoveException() {
        return new GameEngineInvalidMoveException("invalid move", new RuntimeException("cause"));
    }

    private GameEngineSnapshot snapshot(GameStatus status,
                                        CellSymbol currentTurn,
                                        CellSymbol winner,
                                        String cells) {
        return new GameEngineSnapshot(
                new GameState(GAME_ID, status, currentTurn, winner),
                new BoardState(BOARD_ID, GAME_ID, cells));
    }

    private GameSession session(CellSymbol currentTurn, String cells) {
        return GameSession.builder()
                .id(SESSION_ID)
                .gameId(GAME_ID)
                .playerCrossName("Player X")
                .playerNoughtName("Player O")
                .status(SessionStatus.IN_PROGRESS)
                .gameStatus(GameStatus.IN_PROGRESS)
                .currentTurn(currentTurn)
                .boardCells(cells)
                .build();
    }
}
