package com.tictactoe.gameengine.rest.mapper;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.game.dto.MakeMoveRequest;
import com.tictactoe.gameengine.game.model.Game;
import com.tictactoe.gameengine.game.model.GameSnapshot;
import com.tictactoe.gameengine.rest.dto.request.MakeMoveHttpRequest;
import com.tictactoe.gameengine.rest.dto.response.BoardStateResponse;
import com.tictactoe.gameengine.rest.dto.response.GameSnapshotResponse;
import com.tictactoe.gameengine.rest.dto.response.GameStateResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface GameRestMapper {

    GameStateResponse toGameStateResponse(Game game);

    BoardStateResponse toBoardStateResponse(Board board);

    MakeMoveRequest toDomainRequest(MakeMoveHttpRequest httpRequest);

    default GameSnapshotResponse toResponse(GameSnapshot snapshot) {
        GameSnapshotResponse response = new GameSnapshotResponse();
        response.setGame(toGameStateResponse(snapshot.game()));
        response.setBoard(toBoardStateResponse(snapshot.board()));
        return response;
    }
}
