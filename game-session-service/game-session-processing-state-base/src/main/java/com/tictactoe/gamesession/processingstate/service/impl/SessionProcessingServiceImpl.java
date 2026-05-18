package com.tictactoe.gamesession.processingstate.service.impl;

import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;
import com.tictactoe.gamesession.processingstate.repository.SessionProcessingRepository;
import com.tictactoe.gamesession.processingstate.service.SessionProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionProcessingServiceImpl implements SessionProcessingService {

    private static final int MIN_DELAY_MILLIS = 900;
    private static final int MAX_DELAY_MILLIS = 1100;

    private final CommonGenerator generator;
    private final SessionProcessingRepository processingRepository;

    @Value("${session.simulation.failure-retry-delay:PT15S}")
    private Duration failureRetryDelay;

    @Override
    public SessionProcessingState createForSession(UUID sessionId) {
        return processingRepository.create(buildInitProcessingState(sessionId));
    }

    @Override
    public void scheduleNow(UUID sessionId) {
        processingRepository.release(sessionId, generator.now());
    }

    @Override
    public boolean scheduleNowIfNotProcessing(UUID sessionId) {
        return processingRepository.scheduleIfNotProcessing(sessionId, generator.now());
    }

    @Override
    public void scheduleNextMove(UUID sessionId) {
        processingRepository.release(sessionId, nextMoveAt());
    }

    @Override
    public List<SessionProcessingState> claimAvailableForProcessing(Instant now, Duration processingTimeout, int limit) {
        return processingRepository.claimAvailableForProcessing(now, now.minus(processingTimeout), limit);
    }

    @Override
    public SessionProcessingState releaseAfterFailure(UUID sessionId, int maxAttempts) {
        return processingRepository.releaseAfterFailure(
                sessionId,
                generator.now().plus(failureRetryDelay),
                maxAttempts);
    }

    @Override
    public void complete(UUID sessionId) {
        processingRepository.complete(sessionId);
    }

    private SessionProcessingState buildInitProcessingState(UUID sessionId) {
        return SessionProcessingState.builder()
                .id(generator.uuid())
                .sessionId(sessionId)
                .takenForProcessing(false)
                .availableForProcessingAt(null)
                .processingAttempts(0)
                .build();
    }

    private Instant nextMoveAt() {
        int delayMillis = generator.randomInt(MIN_DELAY_MILLIS, MAX_DELAY_MILLIS + 1);
        return generator.now().plusMillis(delayMillis);
    }
}
