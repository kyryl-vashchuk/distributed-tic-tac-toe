package com.tictactoe.gamesession.rest.dto;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;

import java.time.Instant;
import java.util.UUID;

public record MoveRecordResponse(
        UUID id,
        int moveNumber,
        String playerName,
        CellSymbol cell,
        int position,
        GameStatus resultStatus,
        String boardCellsBeforeMove,
        String boardCellsAfterMove,
        Instant createdAt
) {
}
