package com.tictactoe.gameengine.board.service.impl;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.board.repository.BoardRepository;
import com.tictactoe.gameengine.board.service.BoardService;
import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.common.model.GameConstants;
import com.tictactoe.gameengine.common.utils.CommonGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoardServiceImpl implements BoardService {

    private final CommonGenerator generator;
    private final BoardRepository boardRepository;

    @Override
    public Board createForGame(UUID gameId) {
        Board board = buildInitBoard(gameId);
        log.debug("Board created: boardId={}, gameId={}", board.getId(), gameId);
        return boardRepository.create(board);
    }

    @Override
    public Optional<Board> findByGameId(UUID gameId) {
        return boardRepository.findByGameId(gameId);
    }

    @Override
    public Board applyMove(Board board, int position, CellSymbol cell) {
        char[] cells = board.getCells().toCharArray();
        cells[position] = cell.getSymbolAsChar();
        board.setCells(new String(cells));
        return boardRepository.update(board);
    }

    private Board buildInitBoard(UUID gameId) {
        return Board.builder()
                .id(generator.uuid())
                .gameId(gameId)
                .cells(CellSymbol.EMPTY.getSymbol().repeat(GameConstants.TOTAL_CELLS))
                .build();
    }
}
