package com.tictactoe.gamesession.session.scheduler;

import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;
import com.tictactoe.gamesession.processingstate.service.SessionProcessingService;
import com.tictactoe.gamesession.session.service.SessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SessionSimulationSchedulerTest {

    private static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Instant NOW = Instant.parse("2025-01-01T00:00:00Z");

    @Mock
    SessionProcessingService processingService;
    @Mock
    SessionService sessionService;
    @Mock
    CommonGenerator generator;
    @Mock
    ExecutorService sessionSimulationExecutor;
    @InjectMocks
    SessionSimulationScheduler scheduler;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(scheduler, "batchSize", 10);
        ReflectionTestUtils.setField(scheduler, "processingTimeout", Duration.ofMinutes(1));
        ReflectionTestUtils.setField(scheduler, "maxProcessingAttempts", 3);
    }

    @Test
    void given_availableSession_when_processAvailableSessions_then_submitsProcessingTask() {
        SessionProcessingState state = state(0);
        given(generator.now()).willReturn(NOW);
        given(processingService.claimAvailableForProcessing(NOW, Duration.ofMinutes(1), 10))
                .willReturn(List.of(state));
        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);

        scheduler.processAvailableSessions();

        verify(sessionSimulationExecutor).submit(taskCaptor.capture());

        taskCaptor.getValue().run();

        verify(sessionService).processNextMove(SESSION_ID);
    }

    @Test
    void given_processingFailureBelowLimit_when_taskRuns_then_releasesForRetry() {
        SessionProcessingState state = state(0);
        given(generator.now()).willReturn(NOW);
        given(processingService.claimAvailableForProcessing(NOW, Duration.ofMinutes(1), 10))
                .willReturn(List.of(state));
        given(processingService.releaseAfterFailure(SESSION_ID, 3))
                .willReturn(state(1));
        doThrow(new RuntimeException("processing failed"))
                .when(sessionService).processNextMove(SESSION_ID);
        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);

        scheduler.processAvailableSessions();
        verify(sessionSimulationExecutor).submit(taskCaptor.capture());

        taskCaptor.getValue().run();

        verify(processingService).releaseAfterFailure(SESSION_ID, 3);
        verify(sessionService, never()).failSession(SESSION_ID);
    }

    @Test
    void given_processingFailureAtLimit_when_taskRuns_then_marksSessionFailed() {
        SessionProcessingState state = state(2);
        given(generator.now()).willReturn(NOW);
        given(processingService.claimAvailableForProcessing(NOW, Duration.ofMinutes(1), 10))
                .willReturn(List.of(state));
        given(processingService.releaseAfterFailure(SESSION_ID, 3))
                .willReturn(state(3));
        doThrow(new RuntimeException("processing failed"))
                .when(sessionService).processNextMove(SESSION_ID);
        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);

        scheduler.processAvailableSessions();
        verify(sessionSimulationExecutor).submit(taskCaptor.capture());

        taskCaptor.getValue().run();

        verify(processingService).releaseAfterFailure(SESSION_ID, 3);
        verify(sessionService).failSession(SESSION_ID);
    }

    @Test
    void given_noAvailableSessions_when_processAvailableSessions_then_doesNotSubmitTask() {
        given(generator.now()).willReturn(NOW);
        given(processingService.claimAvailableForProcessing(NOW, Duration.ofMinutes(1), 10))
                .willReturn(List.of());

        scheduler.processAvailableSessions();

        verify(sessionSimulationExecutor, never()).submit(any(Runnable.class));
    }

    private SessionProcessingState state(int attempts) {
        return SessionProcessingState.builder()
                .sessionId(SESSION_ID)
                .processingAttempts(attempts)
                .build();
    }
}
