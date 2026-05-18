package com.tictactoe.gamesession.processingstate.mapper;

import com.tictactoe.gamesession.processingstate.entity.SessionProcessingEntity;
import com.tictactoe.gamesession.processingstate.model.SessionProcessingState;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SessionProcessingEntityMapper {
    @Mapping(target = "newEntity", constant = "true")
    SessionProcessingEntity toCreateEntity(SessionProcessingState state);

    SessionProcessingState toModel(SessionProcessingEntity entity);
}
