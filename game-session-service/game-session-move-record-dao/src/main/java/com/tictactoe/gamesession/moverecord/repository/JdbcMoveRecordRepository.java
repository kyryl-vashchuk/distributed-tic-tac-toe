package com.tictactoe.gamesession.moverecord.repository;

import com.tictactoe.gamesession.moverecord.mapper.MoveRecordEntityMapper;
import com.tictactoe.gamesession.moverecord.model.MoveRecord;
import com.tictactoe.gamesession.moverecord.repository.MoveRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JdbcMoveRecordRepository implements MoveRecordRepository {

    private final SpringJdbcMoveRecordRepository springRepo;
    private final MoveRecordEntityMapper mapper;

    @Override
    public MoveRecord create(MoveRecord moveRecord) {
        return mapper.toModel(springRepo.save(mapper.toCreateEntity(moveRecord)));
    }

    @Override
    public List<MoveRecord> findBySessionId(UUID sessionId) {
        return springRepo.findBySessionIdOrderByCreatedAtAsc(sessionId).stream()
                .map(mapper::toModel)
                .toList();
    }
}
