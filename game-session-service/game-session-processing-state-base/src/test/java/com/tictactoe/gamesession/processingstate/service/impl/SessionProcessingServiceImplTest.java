package com.tictactoe.gamesession.processingstate.service.impl;

import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;
import com.tictactoe.gamesession.processingstate.repository.SessionProcessingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SessionProcessingServiceImplTest {

    private static final UUID PROCESSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final Instant NOW = Instant.parse("2025-01-01T00:00:00Z");

    @Mock
    CommonGenerator generator;
    @Mock
    SessionProcessingRepository processingRepository;
    @InjectMocks
    SessionProcessingServiceImpl service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "failureRetryDelay", Duration.ofSeconds(15));
    }

    @Test
    void given_sessionId_when_createForSession_then_persistsInitialState() {
        given(generator.uuid()).willReturn(PROCESSING_ID);
        given(processingRepository.create(any(SessionProcessingState.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        SessionProcessingState result = service.createForSession(SESSION_ID);

        assertThat(result.getId()).isEqualTo(PROCESSING_ID);
        assertThat(result.getSessionId()).isEqualTo(SESSION_ID);
        assertThat(result.isTakenForProcessing()).isFalse();
        assertThat(result.getAvailableForProcessingAt()).isNull();
        assertThat(result.getProcessingAttempts()).isZero();
    }

    @Test
    void given_sessionId_when_scheduleNow_then_releasesAtCurrentTime() {
        given(generator.now()).willReturn(NOW);

        service.scheduleNow(SESSION_ID);

        verify(processingRepository).release(SESSION_ID, NOW);
    }

    @Test
    void given_sessionId_when_scheduleNowIfNotProcessing_then_schedulesOnlyIdleState() {
        given(generator.now()).willReturn(NOW);
        given(processingRepository.scheduleIfNotProcessing(SESSION_ID, NOW)).willReturn(true);

        boolean result = service.scheduleNowIfNotProcessing(SESSION_ID);

        assertThat(result).isTrue();
        verify(processingRepository).scheduleIfNotProcessing(SESSION_ID, NOW);
    }

    @Test
    void given_sessionId_when_scheduleNextMove_then_releasesWithRandomDelayInMillis() {
        given(generator.randomInt(anyInt(), anyInt())).willReturn(1_234);
        given(generator.now()).willReturn(NOW);

        service.scheduleNextMove(SESSION_ID);

        verify(processingRepository).release(SESSION_ID, NOW.plusMillis(1_234));
    }

    @Test
    void given_processingTimeout_when_claimAvailableForProcessing_then_usesStaleThreshold() {
        List<SessionProcessingState> states = List.of(SessionProcessingState.builder().sessionId(SESSION_ID).build());
        given(processingRepository.claimAvailableForProcessing(NOW, NOW.minusSeconds(60), 10))
                .willReturn(states);

        List<SessionProcessingState> result = service.claimAvailableForProcessing(NOW, Duration.ofMinutes(1), 10);

        assertThat(result).isSameAs(states);
    }

    @Test
    void given_failure_when_releaseAfterFailure_then_reschedulesWithFailureDelay() {
        given(generator.now()).willReturn(NOW);
        given(processingRepository.releaseAfterFailure(SESSION_ID, NOW.plusSeconds(15), 5))
                .willReturn(SessionProcessingState.builder()
                        .sessionId(SESSION_ID)
                        .processingAttempts(1)
                        .build());

        SessionProcessingState result = service.releaseAfterFailure(SESSION_ID, 5);

        assertThat(result.getProcessingAttempts()).isEqualTo(1);
        verify(processingRepository).releaseAfterFailure(SESSION_ID, NOW.plusSeconds(15), 5);
    }

    @Test
    void given_sessionId_when_complete_then_delegatesToRepository() {
        service.complete(SESSION_ID);

        verify(processingRepository).complete(SESSION_ID);
    }
}
