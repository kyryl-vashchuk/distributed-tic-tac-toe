package com.tictactoe.gamesession.session.scheduler;

import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;
import com.tictactoe.gamesession.processingstate.service.SessionProcessingService;
import com.tictactoe.gamesession.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;

@Slf4j
@Component
@RequiredArgsConstructor
public class SessionSimulationScheduler {

    private final SessionProcessingService processingService;
    private final SessionService sessionService;
    private final CommonGenerator generator;
    private final ExecutorService sessionSimulationExecutor;

    @Value("${session.simulation.batch-size:20}")
    private int batchSize;

    @Value("${session.simulation.processing-timeout:PT1M}")
    private Duration processingTimeout;

    @Value("${session.simulation.max-processing-attempts:5}")
    private int maxProcessingAttempts;

    @Scheduled(fixedDelayString = "${session.simulation.scheduler-delay:PT1S}")
    public void processAvailableSessions() {
        Instant now = generator.now();
        List<SessionProcessingState> available = processingService.claimAvailableForProcessing(
                now, processingTimeout, batchSize);
        available.forEach(state -> sessionSimulationExecutor.submit(() -> process(state)));
    }

    private void process(SessionProcessingState state) {
        try {
            sessionService.processNextMove(state.getSessionId());
        } catch (Exception e) {
            handleProcessingFailure(state, e);
        }
    }

    private void handleProcessingFailure(SessionProcessingState state, Exception error) {
        SessionProcessingState updatedState = processingService.releaseAfterFailure(
                state.getSessionId(),
                maxProcessingAttempts);
        if (updatedState.getProcessingAttempts() >= maxProcessingAttempts) {
            log.error("Session simulation permanently failed: sessionId={}, attempts={}",
                    state.getSessionId(), maxProcessingAttempts, error);
            sessionService.failSession(state.getSessionId());
        } else {
            log.warn("Session simulation failed, will retry: sessionId={}, attempt={}/{}",
                    state.getSessionId(), updatedState.getProcessingAttempts(), maxProcessingAttempts, error);
        }
    }
}
