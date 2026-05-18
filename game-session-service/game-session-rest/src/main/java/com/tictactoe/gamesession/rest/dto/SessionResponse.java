package com.tictactoe.gamesession.rest.dto;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.session.model.SessionStatus;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class SessionResponse {
    private UUID id;
    private UUID gameId;
    private String playerCrossName;
    private String playerNoughtName;
    private CellSymbol currentTurn;
    private SessionStatus status;
    private GameStatus gameStatus;
    private CellSymbol winner;
    private String boardCells;
    private MoveHistoryResponse moveHistory;
    private Instant createdAt;
    private Instant lastUpdatedAt;
}
