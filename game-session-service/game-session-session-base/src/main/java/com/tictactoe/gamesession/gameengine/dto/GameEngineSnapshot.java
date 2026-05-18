package com.tictactoe.gamesession.gameengine.dto;

import com.tictactoe.gamesession.common.model.GameStatus;

public record GameEngineSnapshot(GameState game, BoardState board) {

    public boolean isTerminal() {
        return game.status() != GameStatus.IN_PROGRESS;
    }
}
