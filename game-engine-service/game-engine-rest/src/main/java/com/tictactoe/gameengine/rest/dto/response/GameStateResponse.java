package com.tictactoe.gameengine.rest.dto.response;

import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.game.model.GameStatus;
import lombok.Data;

@Data
public class GameStateResponse {

    private String id;
    private GameStatus status;
    private CellSymbol currentTurn;
    private CellSymbol winner;
}
