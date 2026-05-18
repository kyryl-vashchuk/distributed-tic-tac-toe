package com.tictactoe.gameengine.board.service;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.common.model.CellSymbol;

import java.util.Optional;
import java.util.UUID;

public interface BoardService {

    Board createForGame(UUID gameId);

    Optional<Board> findByGameId(UUID gameId);

    Board applyMove(Board board, int position, CellSymbol cell);
}
