package com.tictactoe.gamesession.processingstate.repository;

import com.github.database.rider.core.api.configuration.DBUnit;
import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.core.api.dataset.ExpectedDataSet;
import com.github.database.rider.spring.api.DBRider;
import com.tictactoe.gamesession.PostgresIntegrationTest;
import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DBUnit(schema = "public", caseSensitiveTableNames = true)
@DBRider
@SpringBootTest
class JdbcSessionProcessingRepositoryTest extends PostgresIntegrationTest {

    static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Autowired
    SessionProcessingRepository repository;

    static final UUID PROCESSING_ID = UUID.fromString("00000000-0000-0000-0000-0000000000b1");

    @Test
    @DataSet(value = "datasets/session_exists_no_processing.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/processing_state_created.yml",
            ignoreCols = {"id", "created_at", "last_updated_at", "version"})
    void create_persistsProcessingState() {
        SessionProcessingState state = SessionProcessingState.builder()
                .id(PROCESSING_ID)
                .sessionId(SESSION_ID)
                .takenForProcessing(false)
                .processingAttempts(0)
                .build();

        repository.create(state);
    }

    @Test
    @DataSet(value = "datasets/session_in_progress.yml", cleanBefore = true)
    void release_schedulesSessionForProcessing() {
        Instant scheduledAt = Instant.now().plusSeconds(5);

        repository.release(SESSION_ID, scheduledAt);

        List<SessionProcessingState> claimed = repository.claimAvailableForProcessing(
                scheduledAt.plusSeconds(1), scheduledAt.plusSeconds(100), 10);
        assertThat(claimed).hasSize(1);
        assertThat(claimed.getFirst().getSessionId()).isEqualTo(SESSION_ID);
    }

    @Test
    @DataSet(value = "datasets/session_processing_available.yml", cleanBefore = true)
    void scheduleIfNotProcessing_whenAlreadyClaimed_doesNotReleaseActiveProcessing() {
        Instant now = Instant.now();
        List<SessionProcessingState> claimed = repository.claimAvailableForProcessing(
                now, now.minus(1, ChronoUnit.HOURS), 10);

        boolean scheduled = repository.scheduleIfNotProcessing(SESSION_ID, now.plusSeconds(5));
        List<SessionProcessingState> reclaimed = repository.claimAvailableForProcessing(
                now.plusSeconds(6), now.minus(1, ChronoUnit.HOURS), 10);

        assertThat(claimed).hasSize(1);
        assertThat(scheduled).isFalse();
        assertThat(reclaimed).isEmpty();
    }

    @Test
    @DataSet(value = "datasets/session_processing_available.yml", cleanBefore = true)
    void claimAvailableForProcessing_whenAvailable_claimsAndLocks() {
        Instant now = Instant.now();

        List<SessionProcessingState> claimed = repository.claimAvailableForProcessing(
                now, now.minus(1, ChronoUnit.HOURS), 10);

        assertThat(claimed).hasSize(1);
        assertThat(claimed.getFirst().getSessionId()).isEqualTo(SESSION_ID);
        assertThat(claimed.getFirst().isTakenForProcessing()).isTrue();
    }

    @Test
    @DataSet(value = "datasets/session_processing_available.yml", cleanBefore = true)
    void claimAvailableForProcessing_whenNotYetAvailable_returnsEmpty() {
        Instant pastTime = Instant.parse("2024-01-01T00:00:00Z");

        List<SessionProcessingState> claimed = repository.claimAvailableForProcessing(
                pastTime, pastTime.minus(1, ChronoUnit.HOURS), 10);

        assertThat(claimed).isEmpty();
    }

    @Test
    @DataSet(value = "datasets/session_processing_available.yml", cleanBefore = true)
    void releaseAfterFailure_incrementsAttemptsAndReschedules() {
        Instant retryAt = Instant.now().plusSeconds(5);

        SessionProcessingState result = repository.releaseAfterFailure(SESSION_ID, retryAt, 5);

        assertThat(result.getSessionId()).isEqualTo(SESSION_ID);
        assertThat(result.getProcessingAttempts()).isEqualTo(1);
        assertThat(result.isTakenForProcessing()).isFalse();
        assertThat(result.getAvailableForProcessingAt()).isNotNull();
    }

    @Test
    @DataSet(value = "datasets/session_processing_available.yml", cleanBefore = true)
    void releaseAfterFailure_whenMaxAttemptsReached_clearsScheduling() {
        Instant retryAt = Instant.now().plusSeconds(5);

        SessionProcessingState result = repository.releaseAfterFailure(SESSION_ID, retryAt, 1);

        assertThat(result.getProcessingAttempts()).isEqualTo(1);
        assertThat(result.getAvailableForProcessingAt()).isNull();
    }

    @Test
    @DataSet(value = "datasets/session_processing_available.yml", cleanBefore = true)
    void complete_clearsScheduling() {
        repository.complete(SESSION_ID);

        List<SessionProcessingState> claimed = repository.claimAvailableForProcessing(
                Instant.now(), Instant.now().minus(1, ChronoUnit.HOURS), 10);
        assertThat(claimed).isEmpty();
    }
}
