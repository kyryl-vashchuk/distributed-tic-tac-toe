package com.tictactoe.gamesession.processingstate.repository;

import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SessionProcessingRepository {
    SessionProcessingState create(SessionProcessingState state);

    List<SessionProcessingState> claimAvailableForProcessing(Instant now, Instant staleBefore, int limit);

    void release(UUID sessionId, Instant availableForProcessingAt);

    boolean scheduleIfNotProcessing(UUID sessionId, Instant availableForProcessingAt);

    SessionProcessingState releaseAfterFailure(UUID sessionId, Instant availableForProcessingAt, int maxAttempts);

    void complete(UUID sessionId);
}
