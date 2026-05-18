package com.tictactoe.gamesession.session.model;

import com.tictactoe.gamesession.common.model.BaseModel;
import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
public class GameSession extends BaseModel {

    private UUID gameId;
    private String playerCrossName;
    private String playerNoughtName;
    private CellSymbol currentTurn;
    private SessionStatus status;
    private GameStatus gameStatus;
    private CellSymbol winner;
    private String boardCells;
}
