package com.tictactoe.gameengine.board.mapper;

import com.tictactoe.gameengine.board.entity.BoardEntity;
import com.tictactoe.gameengine.board.model.Board;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BoardEntityMapper {

    @Mapping(target = "newEntity", constant = "true")
    BoardEntity toCreateEntity(Board board);

    @Mapping(target = "newEntity", constant = "false")
    BoardEntity toUpdateEntity(Board board);

    Board toModel(BoardEntity entity);
}
