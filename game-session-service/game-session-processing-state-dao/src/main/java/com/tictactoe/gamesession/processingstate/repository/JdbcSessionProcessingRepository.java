package com.tictactoe.gamesession.processingstate.repository;

import com.tictactoe.gamesession.processingstate.mapper.SessionProcessingEntityMapper;
import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;
import com.tictactoe.gamesession.processingstate.repository.SessionProcessingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JdbcSessionProcessingRepository implements SessionProcessingRepository {

    private final SpringJdbcSessionProcessingRepository springRepo;
    private final SessionProcessingEntityMapper mapper;
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SessionProcessingState> rowMapper = (rs, rowNum) -> SessionProcessingState.builder()
            .id(rs.getObject("id", UUID.class))
            .sessionId(rs.getObject("session_id", UUID.class))
            .takenForProcessing(rs.getBoolean("taken_for_processing"))
            .takenForProcessingAt(toInstant(rs.getTimestamp("taken_for_processing_at")))
            .availableForProcessingAt(toInstant(rs.getTimestamp("available_for_processing_at")))
            .processingAttempts(rs.getInt("processing_attempts"))
            .createdAt(toInstant(rs.getTimestamp("created_at")))
            .lastUpdatedAt(toInstant(rs.getTimestamp("last_updated_at")))
            .version(rs.getLong("version"))
            .build();

    @Override
    public SessionProcessingState create(SessionProcessingState state) {
        return mapper.toModel(springRepo.save(mapper.toCreateEntity(state)));
    }

    @Override
    public List<SessionProcessingState> claimAvailableForProcessing(Instant now, Instant staleBefore, int limit) {
        Timestamp timestampNow = Timestamp.from(now);
        return jdbcTemplate.query("""
                with claimed as (
                    select session_id
                    from session_processing
                    where available_for_processing_at is not null
                      and available_for_processing_at <= ?
                      and (taken_for_processing = false or taken_for_processing_at < ?)
                    order by available_for_processing_at, session_id
                    for update skip locked
                    limit ?
                )
                update session_processing
                set taken_for_processing = true, taken_for_processing_at = ?
                from claimed
                where session_processing.session_id = claimed.session_id
                returning session_processing.id,
                          session_processing.session_id,
                          session_processing.taken_for_processing,
                          session_processing.taken_for_processing_at,
                          session_processing.available_for_processing_at,
                          session_processing.processing_attempts,
                          session_processing.created_at,
                          session_processing.last_updated_at,
                          session_processing.version
                """, rowMapper, timestampNow, Timestamp.from(staleBefore), limit, timestampNow);
    }

    @Override
    public void release(UUID sessionId, Instant availableForProcessingAt) {
        springRepo.release(sessionId, availableForProcessingAt);
    }

    @Override
    public boolean scheduleIfNotProcessing(UUID sessionId, Instant availableForProcessingAt) {
        int updated = jdbcTemplate.update("""
                update session_processing
                set taken_for_processing = false,
                    taken_for_processing_at = null,
                    available_for_processing_at = ?,
                    processing_attempts = 0
                where session_id = ?
                  and taken_for_processing = false
                """, Timestamp.from(availableForProcessingAt), sessionId);
        return updated > 0;
    }

    @Override
    public SessionProcessingState releaseAfterFailure(UUID sessionId, Instant availableForProcessingAt, int maxAttempts) {
        return jdbcTemplate.queryForObject("""
                update session_processing
                set taken_for_processing = false,
                    taken_for_processing_at = null,
                    processing_attempts = processing_attempts + 1,
                    available_for_processing_at = case
                        when processing_attempts + 1 >= ? then null
                        else ?::timestamptz
                    end
                where session_id = ?
                returning id, session_id, taken_for_processing, taken_for_processing_at,
                          available_for_processing_at, processing_attempts,
                          created_at, last_updated_at, version
                """, rowMapper, maxAttempts, Timestamp.from(availableForProcessingAt), sessionId);
    }

    @Override
    public void complete(UUID sessionId) {
        springRepo.complete(sessionId);
    }

    private Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
