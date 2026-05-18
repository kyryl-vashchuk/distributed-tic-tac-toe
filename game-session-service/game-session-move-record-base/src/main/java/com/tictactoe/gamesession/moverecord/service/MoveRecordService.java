package com.tictactoe.gamesession.moverecord.service;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.moverecord.model.MoveRecord;

import java.util.List;
import java.util.UUID;

public interface MoveRecordService {
    MoveRecord recordMove(UUID sessionId,
                          UUID gameId,
                          String playerName,
                          CellSymbol cell,
                          int position,
                          String boardCellsBeforeMove,
                          GameStatus resultStatus,
                          String boardCellsAfterMove);

    List<MoveRecord> findBySessionId(UUID sessionId);
}
