package com.tictactoe.gameengine.game.repository;

import com.tictactoe.gameengine.game.mapper.GameEntityMapper;
import com.tictactoe.gameengine.game.model.Game;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JdbcGameRepository implements GameRepository {

    private final SpringJdbcGameRepository springRepo;
    private final GameEntityMapper mapper;

    @Override
    public Game create(Game game) {
        return mapper.toModel(springRepo.save(mapper.toCreateEntity(game)));
    }

    @Override
    public Game update(Game game) {
        return mapper.toModel(springRepo.save(mapper.toUpdateEntity(game)));
    }

    @Override
    public Optional<Game> findById(UUID id) {
        return springRepo.findById(id).map(mapper::toModel);
    }
}
