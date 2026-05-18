package com.tictactoe.gamesession.session.repository;

import com.tictactoe.gamesession.session.mapper.SessionEntityMapper;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.session.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JdbcSessionRepository implements SessionRepository {

    private final SpringJdbcSessionRepository springRepo;
    private final SessionEntityMapper mapper;

    @Override
    public GameSession create(GameSession session) {
        return mapper.toModel(springRepo.save(mapper.toCreateEntity(session)));
    }

    @Override
    public GameSession update(GameSession session) {
        return mapper.toModel(springRepo.save(mapper.toUpdateEntity(session)));
    }

    @Override
    public Optional<GameSession> findById(UUID id) {
        return springRepo.findById(id).map(mapper::toModel);
    }

    @Override
    public List<GameSession> findAll() {
        return springRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(mapper::toModel)
                .toList();
    }
}
