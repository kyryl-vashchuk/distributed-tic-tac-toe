package com.tictactoe.gamesession.gameengine.dto;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import lombok.Data;

import java.util.UUID;

@Data
public class GameStateDto {
    private UUID id;
    private GameStatus status;
    private CellSymbol currentTurn;
    private CellSymbol winner;
}
