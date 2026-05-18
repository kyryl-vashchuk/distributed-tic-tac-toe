package com.tictactoe.gamesession.session.entity;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.dao.entity.BaseEntity;
import com.tictactoe.gamesession.session.model.SessionStatus;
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
@Table(SessionEntity.TABLE_NAME)
public class SessionEntity extends BaseEntity {

    public static final String TABLE_NAME = "game_sessions";

    private UUID gameId;
    private String playerCrossName;
    private String playerNoughtName;
    private CellSymbol currentTurn;
    private SessionStatus status;
    private GameStatus gameStatus;
    private CellSymbol winner;
    private String boardCells;
}
