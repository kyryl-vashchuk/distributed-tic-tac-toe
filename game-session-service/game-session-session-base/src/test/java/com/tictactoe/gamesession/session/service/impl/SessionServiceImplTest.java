package com.tictactoe.gamesession.session.service.impl;

import com.tictactoe.gamesession.gameengine.client.GameEngineClient;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.gameengine.dto.BoardState;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshot;
import com.tictactoe.gamesession.gameengine.dto.GameState;
import com.tictactoe.gamesession.session.exception.SessionNotFoundException;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.session.model.SessionStatus;
import com.tictactoe.gamesession.session.repository.SessionRepository;
import com.tictactoe.gamesession.session.service.SessionMoveService;
import com.tictactoe.gamesession.processingstate.service.SessionProcessingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.tictactoe.gamesession.common.model.CellSymbol.CROSS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SessionServiceImplTest {

    static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    @Mock
    CommonGenerator generator;
    @Mock
    GameEngineClient gameEngineClient;
    @Mock
    SessionRepository sessionRepository;
    @Mock
    SessionMoveService sessionMoveService;
    @Mock
    SessionProcessingService processingService;
    @Mock
    ApplicationEventPublisher eventPublisher;
    @InjectMocks
    SessionServiceImpl sessionService;

    @Test
    void given_engineCreatesGame_when_createSession_then_persistsSessionAndProcessingState() {
        given(generator.uuid()).willReturn(SESSION_ID);
        given(gameEngineClient.createGame(SESSION_ID)).willReturn(snapshot(GameStatus.IN_PROGRESS, CROSS, null, "---------"));
        given(sessionRepository.create(any(GameSession.class))).willAnswer(inv -> {
            GameSession session = inv.getArgument(0);
            return session;
        });
        given(sessionRepository.update(any(GameSession.class))).willAnswer(inv -> inv.getArgument(0));

        GameSession result = sessionService.createSession();

        assertThat(result.getGameId()).isEqualTo(SESSION_ID);
        assertThat(result.getStatus()).isEqualTo(SessionStatus.CREATED);
        assertThat(result.getCurrentTurn()).isEqualTo(CROSS);
        assertThat(result.getBoardCells()).isEqualTo("---------");
        verify(processingService).createForSession(SESSION_ID);
    }

    @Test
    void given_existingSession_when_requestSimulation_then_marksInProgressAndSchedulesNow() {
        GameSession session = session(SessionStatus.CREATED, GameStatus.IN_PROGRESS, CROSS, "---------");
        given(sessionRepository.findById(SESSION_ID)).willReturn(Optional.of(session));
        given(sessionRepository.update(any(GameSession.class))).willAnswer(inv -> inv.getArgument(0));

        GameSession result = sessionService.requestSimulation(SESSION_ID);

        assertThat(result.getStatus()).isEqualTo(SessionStatus.IN_PROGRESS);
        verify(processingService).scheduleNowIfNotProcessing(SESSION_ID);
    }

    @Test
    void given_missingSession_when_getSession_then_throwsNotFoundException() {
        given(sessionRepository.findById(SESSION_ID)).willReturn(Optional.empty());

        assertThatThrownBy(() -> sessionService.getSession(SESSION_ID))
                .isInstanceOf(SessionNotFoundException.class);
    }

    @Test
    void given_sessionsExist_when_getSessions_then_returnsRepositorySessions() {
        List<GameSession> sessions = List.of(session(SessionStatus.CREATED, GameStatus.IN_PROGRESS, CROSS, "---------"));
        given(sessionRepository.findAll()).willReturn(sessions);

        List<GameSession> result = sessionService.getSessions();

        assertThat(result).isSameAs(sessions);
    }

    @Test
    void given_sessionId_when_processNextMove_then_delegatesToSessionMoveService() {
        sessionService.processNextMove(SESSION_ID);

        verify(sessionMoveService).executeNextMove(SESSION_ID);
    }

    private GameEngineSnapshot snapshot(GameStatus status,
                                        com.tictactoe.gamesession.common.model.CellSymbol currentTurn,
                                        com.tictactoe.gamesession.common.model.CellSymbol winner,
                                        String cells) {
        return new GameEngineSnapshot(
                new GameState(SESSION_ID, status, currentTurn, winner),
                new BoardState(BOARD_ID, SESSION_ID, cells));
    }

    private GameSession session(SessionStatus sessionStatus,
                                GameStatus gameStatus,
                                com.tictactoe.gamesession.common.model.CellSymbol currentTurn,
                                String cells) {
        return GameSession.builder()
                .id(SESSION_ID)
                .gameId(GAME_ID)
                .playerCrossName("Player X")
                .playerNoughtName("Player O")
                .status(sessionStatus)
                .gameStatus(gameStatus)
                .currentTurn(currentTurn)
                .boardCells(cells)
                .build();
    }
}
