package com.tictactoe.gameengine.board.entity;

import com.tictactoe.gameengine.dao.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
@Table(BoardEntity.TABLE_NAME)
public class BoardEntity extends BaseEntity {

    public static final String TABLE_NAME = "boards";

    private UUID gameId;
    private String cells;
}
