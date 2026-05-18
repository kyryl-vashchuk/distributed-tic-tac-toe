package com.tictactoe.gamesession.session.service.impl;

import com.tictactoe.gamesession.gameengine.client.GameEngineClient;
import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshot;
import com.tictactoe.gamesession.gameengine.dto.MakeMoveCommand;
import com.tictactoe.gamesession.session.event.SessionChangedEvent;
import com.tictactoe.gamesession.gameengine.exception.GameEngineInvalidMoveException;
import com.tictactoe.gamesession.session.exception.SessionNotFoundException;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.session.model.SessionStatus;
import com.tictactoe.gamesession.session.repository.SessionRepository;
import com.tictactoe.gamesession.session.service.GameMoveSelector;
import com.tictactoe.gamesession.moverecord.service.MoveRecordService;
import com.tictactoe.gamesession.session.service.SessionMoveService;
import com.tictactoe.gamesession.processingstate.service.SessionProcessingService;
import com.tictactoe.gamesession.session.util.GameSessionSnapshots;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionMoveServiceImpl implements SessionMoveService {

    private final GameMoveSelector gameMoveSelector;
    private final GameEngineClient gameEngineClient;
    private final SessionRepository sessionRepository;
    private final MoveRecordService moveRecordService;
    private final SessionProcessingService processingService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void executeNextMove(UUID sessionId) {
        GameSession session = findSession(sessionId);
        processNextMove(session);
    }

    private void processNextMove(GameSession session) {
        if (GameSessionSnapshots.isFinished(session)) {
            completeSession(session);
            return;
        }

        Optional<Integer> position = gameMoveSelector.nextMove(session.getBoardCells(), session.getCurrentTurn());
        if (position.isEmpty()) {
            log.warn("No more moves found for session {}", session.getId());
            completeSession(session);
            return;
        }

        MoveResult result = executeWithSingleRecovery(
                session,
                session.getCurrentTurn(),
                position.get(),
                session.getBoardCells());
        saveResult(session, result);
    }

    private MoveResult executeWithSingleRecovery(GameSession session,
                                                 CellSymbol cell,
                                                 int position,
                                                 String boardCellsBeforeMove) {
        try {
            return executeMove(session, cell, position, boardCellsBeforeMove);
        } catch (GameEngineInvalidMoveException e) {
            log.warn("Move rejected by game engine, recovering state: sessionId={}, gameId={}",
                    session.getId(), session.getGameId(), e);
            return recoverAndRecalculate(session, e);
        }
    }

    private MoveResult recoverAndRecalculate(GameSession session, GameEngineInvalidMoveException cause) {
        GameEngineSnapshot recoveredSnapshot = gameEngineClient.getGame(session.getGameId());
        if (GameSessionSnapshots.hasSameBoard(session, recoveredSnapshot)) {
            log.warn("State unchanged after recovery, skipping recalculation: sessionId={}, gameId={}",
                    session.getId(), session.getGameId());
            throw cause;
        }
        if (recoveredSnapshot.isTerminal()) {
            log.warn("Recovered terminal game state: sessionId={}, gameId={}, gameStatus={}",
                    session.getId(),
                    session.getGameId(),
                    recoveredSnapshot.game().status());
            return MoveResult.recovered(recoveredSnapshot);
        }

        Optional<Integer> recalculatedPosition = gameMoveSelector.nextMove(
                recoveredSnapshot.board().cells(),
                recoveredSnapshot.game().currentTurn());
        if (recalculatedPosition.isEmpty()) {
            return MoveResult.recovered(recoveredSnapshot);
        }

        log.warn("State recovered, recalculating move: sessionId={}, gameId={}",
                session.getId(), session.getGameId());
        return executeMove(
                session,
                recoveredSnapshot.game().currentTurn(),
                recalculatedPosition.get(),
                recoveredSnapshot.board().cells());
    }

    private MoveResult executeMove(GameSession session,
                                   CellSymbol cell,
                                   int position,
                                   String boardCellsBeforeMove) {
        GameEngineSnapshot snapshot = gameEngineClient.makeMove(
                session.getGameId(),
                new MakeMoveCommand(cell, position));
        return MoveResult.applied(cell, position, boardCellsBeforeMove, snapshot);
    }

    private void saveResult(GameSession session, MoveResult result) {
        GameSessionSnapshots.apply(session, result.snapshot());
        if (!result.moveApplied() || result.snapshot().isTerminal()) {
            session.setStatus(SessionStatus.COMPLETED);
        }

        GameSession updatedSession = sessionRepository.update(session);
        if (result.moveApplied()) {
            recordMove(updatedSession, result);
            log.info("Session move processed: sessionId={}, gameId={}, cell={}, position={}, gameStatus={}",
                    session.getId(),
                    session.getGameId(),
                    result.cell(),
                    result.position(),
                    result.snapshot().game().status());
        }
        publishSessionChanged(updatedSession);
        updateProcessingState(updatedSession);
    }

    private void recordMove(GameSession session, MoveResult result) {
        moveRecordService.recordMove(
                session.getId(),
                session.getGameId(),
                playerName(session, result.cell()),
                result.cell(),
                result.position(),
                result.boardCellsBeforeMove(),
                result.snapshot().game().status(),
                result.snapshot().board().cells());
    }

    private void updateProcessingState(GameSession session) {
        if (session.getStatus() == SessionStatus.COMPLETED) {
            completeProcessing(session);
            return;
        }
        processingService.scheduleNextMove(session.getId());
    }

    private void completeSession(GameSession session) {
        updateStatusAndPublish(session, SessionStatus.COMPLETED);
        completeProcessing(session);
    }

    private void completeProcessing(GameSession session) {
        processingService.complete(session.getId());
        log.info("Session completed: sessionId={}, gameStatus={}, winner={}",
                session.getId(), session.getGameStatus(), session.getWinner());
    }

    private GameSession findSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId.toString()));
    }

    private String playerName(GameSession session, CellSymbol cell) {
        return cell == CellSymbol.CROSS ? session.getPlayerCrossName() : session.getPlayerNoughtName();
    }

    private void publishSessionChanged(GameSession session) {
        eventPublisher.publishEvent(new SessionChangedEvent(session.getId()));
    }

    private GameSession updateStatusAndPublish(GameSession session, SessionStatus status) {
        session.setStatus(status);
        GameSession updatedSession = sessionRepository.update(session);
        publishSessionChanged(updatedSession);
        return updatedSession;
    }

    private record MoveResult(CellSymbol cell,
                              int position,
                              String boardCellsBeforeMove,
                              GameEngineSnapshot snapshot,
                              boolean moveApplied) {

        static MoveResult applied(CellSymbol cell,
                                  int position,
                                  String boardCellsBeforeMove,
                                  GameEngineSnapshot snapshot) {
            return new MoveResult(cell, position, boardCellsBeforeMove, snapshot, true);
        }

        static MoveResult recovered(GameEngineSnapshot snapshot) {
            return new MoveResult(null, -1, null, snapshot, false);
        }
    }
}
