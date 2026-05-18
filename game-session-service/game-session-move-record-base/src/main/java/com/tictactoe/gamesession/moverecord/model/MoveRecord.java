package com.tictactoe.gamesession.moverecord.model;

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
public class MoveRecord extends BaseModel {
    private UUID sessionId;
    private UUID gameId;
    private int moveNumber;
    private String playerName;
    private CellSymbol cell;
    private int position;
    private GameStatus resultStatus;
    private String boardCellsBeforeMove;
    private String boardCellsAfterMove;
}
