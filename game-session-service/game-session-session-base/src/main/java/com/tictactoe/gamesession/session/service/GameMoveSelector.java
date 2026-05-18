package com.tictactoe.gamesession.session.service;

import com.tictactoe.gamesession.common.model.CellSymbol;

import java.util.Optional;

public interface GameMoveSelector {
    Optional<Integer> nextMove(String boardCells, CellSymbol cell);
}
