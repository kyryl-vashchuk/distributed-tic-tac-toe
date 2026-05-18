package com.tictactoe.gamesession.moverecord.entity;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.dao.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
@Table(MoveRecordEntity.TABLE_NAME)
public class MoveRecordEntity extends BaseEntity {

    public static final String TABLE_NAME = "session_moves";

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
