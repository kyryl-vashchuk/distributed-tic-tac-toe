package com.tictactoe.gamesession.moverecord.service.impl;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.moverecord.model.MoveRecord;
import com.tictactoe.gamesession.moverecord.repository.MoveRecordRepository;
import com.tictactoe.gamesession.moverecord.service.MoveRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MoveRecordServiceImpl implements MoveRecordService {

    private static final char EMPTY = CellSymbol.EMPTY.getSymbolAsChar();

    private final CommonGenerator generator;
    private final MoveRecordRepository moveRecordRepository;

    @Override
    public MoveRecord recordMove(UUID sessionId,
                                 UUID gameId,
                                 String playerName,
                                 CellSymbol cell,
                                 int position,
                                 String boardCellsBeforeMove,
                                 GameStatus resultStatus,
                                 String boardCellsAfterMove) {
        return moveRecordRepository.create(MoveRecord.builder()
                .id(generator.uuid())
                .sessionId(sessionId)
                .gameId(gameId)
                .moveNumber(nextMoveNumber(boardCellsBeforeMove))
                .playerName(playerName)
                .cell(cell)
                .position(position)
                .resultStatus(resultStatus)
                .boardCellsBeforeMove(boardCellsBeforeMove)
                .boardCellsAfterMove(boardCellsAfterMove)
                .build());
    }

    @Override
    public List<MoveRecord> findBySessionId(UUID sessionId) {
        return moveRecordRepository.findBySessionId(sessionId);
    }

    private int nextMoveNumber(String boardCellsBeforeMove) {
        int occupiedCells = 0;
        for (int i = 0; i < boardCellsBeforeMove.length(); i++) {
            if (boardCellsBeforeMove.charAt(i) != EMPTY) {
                occupiedCells++;
            }
        }
        return occupiedCells + 1;
    }
}
