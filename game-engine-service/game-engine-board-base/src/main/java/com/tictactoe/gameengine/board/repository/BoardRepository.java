package com.tictactoe.gameengine.board.repository;

import com.tictactoe.gameengine.board.model.Board;

import java.util.Optional;
import java.util.UUID;

public interface BoardRepository {

    Board create(Board board);

    Board update(Board board);

    Optional<Board> findByGameId(UUID gameId);
}
