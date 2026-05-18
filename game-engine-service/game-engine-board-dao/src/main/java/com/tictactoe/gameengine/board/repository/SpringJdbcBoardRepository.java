package com.tictactoe.gameengine.board.repository;

import com.tictactoe.gameengine.board.entity.BoardEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringJdbcBoardRepository extends CrudRepository<BoardEntity, UUID> {
    Optional<BoardEntity> findByGameId(UUID gameId);
}
