package com.tictactoe.gameengine.game.service;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.game.dto.MakeMoveRequest;
import com.tictactoe.gameengine.game.model.Game;

public interface GameMoveValidator {
    void validate(Game game, Board board, MakeMoveRequest request);
}
