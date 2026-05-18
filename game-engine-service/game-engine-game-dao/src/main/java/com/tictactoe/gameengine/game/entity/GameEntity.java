package com.tictactoe.gameengine.game.entity;

import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.dao.entity.BaseEntity;
import com.tictactoe.gameengine.game.model.GameStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.relational.core.mapping.Table;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
@Table(GameEntity.TABLE_NAME)
public class GameEntity extends BaseEntity {

    public static final String TABLE_NAME = "games";

    private GameStatus status;
    private CellSymbol currentTurn;
    private CellSymbol winner;
}
