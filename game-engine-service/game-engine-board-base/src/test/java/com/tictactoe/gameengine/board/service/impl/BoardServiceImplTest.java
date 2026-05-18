package com.tictactoe.gameengine.board.service.impl;

import com.tictactoe.gameengine.board.fixture.BoardFixture;
import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.board.repository.BoardRepository;
import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.common.utils.CommonGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BoardServiceImplTest {

    @Mock CommonGenerator generator;
    @Mock BoardRepository boardRepository;
    @InjectMocks BoardServiceImpl boardService;

    @Test
    void given_gameId_when_createForGame_then_savesAndReturnsBoardWithEmptyCells() {
        given(generator.uuid()).willReturn(BoardFixture.BOARD_ID);
        given(boardRepository.create(any(Board.class))).willAnswer(inv -> inv.getArgument(0));

        Board result = boardService.createForGame(BoardFixture.GAME_ID);

        assertThat(result.getId()).isEqualTo(BoardFixture.BOARD_ID);
        assertThat(result.getGameId()).isEqualTo(BoardFixture.GAME_ID);
        assertThat(result.getCells()).isEqualTo(BoardFixture.EMPTY_CELLS);
        verify(boardRepository).create(any(Board.class));
    }

    @Test
    void given_gameId_when_findByGameId_then_returnsBoard() {
        Board board = BoardFixture.emptyBoard();
        given(boardRepository.findByGameId(BoardFixture.GAME_ID)).willReturn(Optional.of(board));

        Optional<Board> result = boardService.findByGameId(BoardFixture.GAME_ID);

        assertThat(result).isPresent().contains(board);
    }

    @Test
    void given_boardAndCrossAtPosition4_when_applyMove_then_updatesCellAtPosition4() {
        Board board = BoardFixture.emptyBoard();
        given(boardRepository.update(any(Board.class))).willAnswer(inv -> inv.getArgument(0));

        Board result = boardService.applyMove(board, 4, CellSymbol.CROSS);

        assertThat(result.getCells()).isEqualTo("----X----");
        verify(boardRepository).update(board);
    }

    @Test
    void given_boardAndNoughtAtPosition0_when_applyMove_then_updatesCellAtPosition0() {
        Board board = BoardFixture.emptyBoard();
        given(boardRepository.update(any(Board.class))).willAnswer(inv -> inv.getArgument(0));

        Board result = boardService.applyMove(board, 0, CellSymbol.NOUGHT);

        assertThat(result.getCells()).isEqualTo("O--------");
        verify(boardRepository).update(board);
    }
}
