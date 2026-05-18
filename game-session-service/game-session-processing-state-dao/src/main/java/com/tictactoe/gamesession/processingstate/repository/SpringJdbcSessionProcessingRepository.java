package com.tictactoe.gamesession.processingstate.repository;

import com.tictactoe.gamesession.processingstate.entity.SessionProcessingEntity;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface SpringJdbcSessionProcessingRepository extends CrudRepository<SessionProcessingEntity, UUID> {

    @Modifying
    @Query("update session_processing set taken_for_processing = false, taken_for_processing_at = null, available_for_processing_at = :availableForProcessingAt, processing_attempts = 0 where session_id = :sessionId")
    void release(@Param("sessionId") UUID sessionId, @Param("availableForProcessingAt") Instant availableForProcessingAt);

    @Modifying
    @Query("update session_processing set taken_for_processing = false, taken_for_processing_at = null, available_for_processing_at = null where session_id = :sessionId")
    void complete(@Param("sessionId") UUID sessionId);
}
