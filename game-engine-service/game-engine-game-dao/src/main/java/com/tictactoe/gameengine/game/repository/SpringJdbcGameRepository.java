package com.tictactoe.gameengine.game.repository;

import com.tictactoe.gameengine.game.entity.GameEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface SpringJdbcGameRepository extends CrudRepository<GameEntity, UUID> {
}
