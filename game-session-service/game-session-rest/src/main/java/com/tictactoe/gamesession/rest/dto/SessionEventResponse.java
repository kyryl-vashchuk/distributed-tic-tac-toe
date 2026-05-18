package com.tictactoe.gamesession.rest.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SessionEventResponse {
    private SessionResponse session;
    private MoveHistoryResponse moveHistory;
}
