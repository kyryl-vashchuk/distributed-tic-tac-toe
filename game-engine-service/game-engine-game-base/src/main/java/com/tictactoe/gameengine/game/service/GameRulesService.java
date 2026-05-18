package com.tictactoe.gameengine.game.service;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.common.model.CellSymbol;

public interface GameRulesService {

    boolean isWin(Board board, CellSymbol cell, int position);

    boolean isDraw(Board board);
}
