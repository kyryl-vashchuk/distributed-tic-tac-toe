package com.tictactoe.gamesession.moverecord.repository;

import com.tictactoe.gamesession.moverecord.model.MoveRecord;

import java.util.List;
import java.util.UUID;

public interface MoveRecordRepository {
    MoveRecord create(MoveRecord moveRecord);

    List<MoveRecord> findBySessionId(UUID sessionId);
}
