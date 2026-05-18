package com.tictactoe.gameengine.game.model;

import com.tictactoe.gameengine.board.model.Board;

public record GameSnapshot(Game game, Board board) {
}
