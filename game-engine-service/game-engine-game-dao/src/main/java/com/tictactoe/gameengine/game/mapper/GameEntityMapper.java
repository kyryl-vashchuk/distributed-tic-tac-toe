package com.tictactoe.gameengine.game.mapper;

import com.tictactoe.gameengine.game.entity.GameEntity;
import com.tictactoe.gameengine.game.model.Game;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GameEntityMapper {

    @Mapping(target = "newEntity", constant = "true")
    GameEntity toCreateEntity(Game game);

    @Mapping(target = "newEntity", constant = "false")
    GameEntity toUpdateEntity(Game game);

    Game toModel(GameEntity entity);
}
