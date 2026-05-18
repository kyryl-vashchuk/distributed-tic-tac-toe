package com.tictactoe.gamesession.rest.mapper;

import com.tictactoe.gamesession.rest.dto.MoveHistoryResponse;
import com.tictactoe.gamesession.rest.dto.MoveRecordResponse;
import com.tictactoe.gamesession.rest.dto.SessionResponse;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.moverecord.model.MoveRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SessionMapper {

    @Mapping(target = "moveHistory", ignore = true)
    SessionResponse toResponse(GameSession session);

    MoveRecordResponse toMoveRecordResponse(MoveRecord moveRecord);

    List<SessionResponse> toResponses(List<GameSession> sessions);

    default SessionResponse toResponse(GameSession session, List<MoveRecord> moves) {
        SessionResponse response = toResponse(session);
        response.setMoveHistory(toMoveHistoryResponse(session.getId(), moves));
        return response;
    }

    default MoveHistoryResponse toMoveHistoryResponse(UUID sessionId, List<MoveRecord> moves) {
        return MoveHistoryResponse.builder()
                .sessionId(sessionId)
                .moves(moves.stream().map(this::toMoveRecordResponse).toList())
                .build();
    }
}
