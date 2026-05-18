package com.tictactoe.gamesession.session.service.impl;

import com.tictactoe.gamesession.gameengine.client.GameEngineClient;
import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshot;
import com.tictactoe.gamesession.session.event.SessionChangedEvent;
import com.tictactoe.gamesession.session.exception.SessionNotFoundException;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.session.model.SessionStatus;
import com.tictactoe.gamesession.session.repository.SessionRepository;
import com.tictactoe.gamesession.session.service.SessionMoveService;
import com.tictactoe.gamesession.processingstate.service.SessionProcessingService;
import com.tictactoe.gamesession.session.service.SessionService;
import com.tictactoe.gamesession.session.util.GameSessionSnapshots;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private static final String[] PLAYER_NAMES = {
            "Ada", "Linus", "Grace", "Ken", "Margaret", "Dennis", "Barbara", "Alan"
    };

    private final CommonGenerator generator;
    private final GameEngineClient gameEngineClient;
    private final SessionRepository sessionRepository;
    private final SessionMoveService sessionMoveService;
    private final SessionProcessingService processingService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public GameSession createSession() {
        GameSession session = sessionRepository.create(buildInitialSession(generator.uuid()));
        processingService.createForSession(session.getId());

        GameSession createdSession = createRemoteGame(session);
        publishSessionChanged(createdSession);
        log.info("Session created: sessionId={}, gameId={}", createdSession.getId(), createdSession.getGameId());
        return createdSession;
    }

    @Override
    public GameSession getSession(UUID sessionId) {
        return findSession(sessionId);
    }

    @Override
    public List<GameSession> getSessions() {
        return sessionRepository.findAll();
    }

    @Transactional
    @Override
    public GameSession requestSimulation(UUID sessionId) {
        GameSession session = findSession(sessionId);

        if (session.getStatus() == SessionStatus.COMPLETED) {
            return session;
        }

        updateStatus(session, SessionStatus.IN_PROGRESS);

        boolean scheduled = processingService.scheduleNowIfNotProcessing(sessionId);
        if (!scheduled) {
            log.info("Simulation is already being processed: sessionId={}", sessionId);
        }

        publishSessionChanged(session);
        log.info("Simulation requested: sessionId={}", sessionId);

        return session;
    }

    @Transactional
    @Override
    public void processNextMove(UUID sessionId) {
        sessionMoveService.executeNextMove(sessionId);
    }

    @Transactional
    @Override
    public void failSession(UUID sessionId) {
        GameSession session = findSession(sessionId);
        updateStatusAndPublish(session, SessionStatus.FAILED);
        log.error("Session marked as failed: sessionId={}, gameId={}", session.getId(), session.getGameId());
    }

    private GameSession createRemoteGame(GameSession session) {
        try {
            GameEngineSnapshot snapshot = gameEngineClient.createGame(session.getGameId());
            GameSessionSnapshots.apply(session, snapshot);
            return sessionRepository.update(session);
        } catch (RuntimeException e) {
            markSessionFailed(session, e);
            throw e;
        }
    }

    private void markSessionFailed(GameSession session, RuntimeException e) {
        updateStatusAndPublish(session, SessionStatus.FAILED);
        log.error("Failed to initialize remote game for session: sessionId={}, gameId={}",
                session.getId(), session.getGameId(), e);
    }

    private GameSession findSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId.toString()));
    }

    private GameSession buildInitialSession(UUID sessionId) {
        return GameSession.builder()
                .id(sessionId)
                .gameId(sessionId)
                .playerCrossName(randomPlayerName(CellSymbol.CROSS))
                .playerNoughtName(randomPlayerName(CellSymbol.NOUGHT))
                .currentTurn(CellSymbol.CROSS)
                .status(SessionStatus.CREATED)
                .gameStatus(GameStatus.IN_PROGRESS)
                .boardCells(CellSymbol.EMPTY.getSymbol().repeat(9))
                .build();
    }

    private String randomPlayerName(CellSymbol symbol) {
        String name = PLAYER_NAMES[generator.randomInt(0, PLAYER_NAMES.length)];
        return name + " " + symbol.getSymbol();
    }

    private void publishSessionChanged(GameSession session) {
        eventPublisher.publishEvent(new SessionChangedEvent(session.getId()));
    }

    private GameSession updateStatus(GameSession session, SessionStatus status) {
        session.setStatus(status);
        return sessionRepository.update(session);
    }

    private GameSession updateStatusAndPublish(GameSession session, SessionStatus status) {
        GameSession updatedSession = updateStatus(session, status);
        publishSessionChanged(updatedSession);
        return updatedSession;
    }

}
