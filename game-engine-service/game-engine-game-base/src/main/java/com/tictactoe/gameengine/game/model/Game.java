package com.tictactoe.gameengine.game.model;

import com.tictactoe.gameengine.common.model.BaseModel;
import com.tictactoe.gameengine.common.model.CellSymbol;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
public class Game extends BaseModel {
    private GameStatus status;
    private CellSymbol currentTurn;
    private CellSymbol winner;
}
