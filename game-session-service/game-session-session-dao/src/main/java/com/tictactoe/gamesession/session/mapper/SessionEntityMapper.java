package com.tictactoe.gamesession.session.mapper;

import com.tictactoe.gamesession.session.entity.SessionEntity;
import com.tictactoe.gamesession.session.model.GameSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SessionEntityMapper {
    @Mapping(target = "newEntity", constant = "true")
    SessionEntity toCreateEntity(GameSession session);

    @Mapping(target = "newEntity", constant = "false")
    SessionEntity toUpdateEntity(GameSession session);

    GameSession toModel(SessionEntity entity);
}
