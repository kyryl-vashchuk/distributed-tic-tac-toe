package com.tictactoe.gamesession.gameengine.dto;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;

import java.util.UUID;

public record GameState(UUID id, GameStatus status, CellSymbol currentTurn, CellSymbol winner) {
}
