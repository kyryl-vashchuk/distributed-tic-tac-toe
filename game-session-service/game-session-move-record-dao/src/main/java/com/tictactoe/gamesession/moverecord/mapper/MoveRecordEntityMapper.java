package com.tictactoe.gamesession.moverecord.mapper;

import com.tictactoe.gamesession.moverecord.entity.MoveRecordEntity;
import com.tictactoe.gamesession.moverecord.model.MoveRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MoveRecordEntityMapper {
    @Mapping(target = "newEntity", constant = "true")
    MoveRecordEntity toCreateEntity(MoveRecord moveRecord);

    MoveRecord toModel(MoveRecordEntity entity);
}
