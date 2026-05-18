package com.tictactoe.gamesession.processingstate.service;

import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SessionProcessingService {
    SessionProcessingState createForSession(UUID sessionId);

    void scheduleNow(UUID sessionId);

    boolean scheduleNowIfNotProcessing(UUID sessionId);

    void scheduleNextMove(UUID sessionId);

    List<SessionProcessingState> claimAvailableForProcessing(Instant now, Duration processingTimeout, int limit);

    SessionProcessingState releaseAfterFailure(UUID sessionId, int maxAttempts);

    void complete(UUID sessionId);
}
