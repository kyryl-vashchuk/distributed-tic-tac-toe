package com.tictactoe.gamesession.moverecord.repository;

import com.tictactoe.gamesession.moverecord.entity.MoveRecordEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface SpringJdbcMoveRecordRepository extends CrudRepository<MoveRecordEntity, UUID> {
    List<MoveRecordEntity> findBySessionIdOrderByCreatedAtAsc(UUID sessionId);
}
