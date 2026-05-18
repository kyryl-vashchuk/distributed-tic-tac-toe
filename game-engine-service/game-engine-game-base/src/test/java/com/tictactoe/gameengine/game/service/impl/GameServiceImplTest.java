package com.tictactoe.gameengine.game.service.impl;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.board.service.BoardService;
import com.tictactoe.gameengine.common.utils.CommonGenerator;
import com.tictactoe.gameengine.game.fixture.GameFixture;
import com.tictactoe.gameengine.game.exception.GameNotFoundException;
import com.tictactoe.gameengine.game.model.Game;
import com.tictactoe.gameengine.game.model.GameSnapshot;
import com.tictactoe.gameengine.game.model.GameStatus;
import com.tictactoe.gameengine.game.repository.GameRepository;
import com.tictactoe.gameengine.game.service.GameMoveValidator;
import com.tictactoe.gameengine.game.service.GameRulesService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.tictactoe.gameengine.common.model.CellSymbol.CROSS;
import static com.tictactoe.gameengine.common.model.CellSymbol.NOUGHT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

    @Mock
    CommonGenerator generator;
    @Mock
    GameRepository gameRepository;
    @Mock
    BoardService boardService;
    @Mock
    GameMoveValidator moveValidator;
    @Mock
    GameRulesService gameRulesService;
    @InjectMocks
    GameServiceImpl gameService;

    @Test
    void given_freshState_when_createGame_then_returnsInProgressSnapshotWithCrossTurn() {
        Game game = GameFixture.inProgressGame();
        Board board = GameFixture.emptyBoard();
        given(generator.uuid()).willReturn(GameFixture.GAME_ID);
        given(gameRepository.create(any(Game.class))).willReturn(game);
        given(boardService.createForGame(GameFixture.GAME_ID)).willReturn(board);

        GameSnapshot snapshot = gameService.createGame(null);

        assertThat(snapshot.game().getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(snapshot.game().getCurrentTurn()).isEqualTo(CROSS);
        assertThat(snapshot.board().getCells()).isEqualTo(GameFixture.EMPTY_CELLS);
    }

    @Test
    void given_gameId_when_createGame_then_usesProvidedGameId() {
        Game game = GameFixture.inProgressGame();
        Board board = GameFixture.emptyBoard();
        given(gameRepository.create(any(Game.class))).willReturn(game);
        given(boardService.createForGame(GameFixture.GAME_ID)).willReturn(board);

        GameSnapshot snapshot = gameService.createGame(GameFixture.GAME_ID);

        assertThat(snapshot.game().getId()).isEqualTo(GameFixture.GAME_ID);
        assertThat(snapshot.board().getGameId()).isEqualTo(GameFixture.GAME_ID);
    }

    @Test
    void given_existingGame_when_getGame_then_returnsSnapshotWithGameAndBoard() {
        Game game = GameFixture.inProgressGame();
        Board board = GameFixture.emptyBoard();
        given(gameRepository.findById(GameFixture.GAME_ID)).willReturn(Optional.of(game));
        given(boardService.findByGameId(GameFixture.GAME_ID)).willReturn(Optional.of(board));

        GameSnapshot snapshot = gameService.getGame(GameFixture.GAME_ID);

        assertThat(snapshot.game()).isEqualTo(game);
        assertThat(snapshot.board()).isEqualTo(board);
    }

    @Test
    void given_nonExistentGameId_when_getGame_then_throwsNotFoundException() {
        given(gameRepository.findById(GameFixture.GAME_ID)).willReturn(Optional.empty());

        assertThatThrownBy(() -> gameService.getGame(GameFixture.GAME_ID))
                .isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void given_validCrossMove_when_makeMove_then_returnsBoardWithCrossAndNoughtTurn() {
        Game game = GameFixture.inProgressGame();
        Board board = GameFixture.emptyBoard();
        Board updatedBoard = GameFixture.boardWithCells("----X----");

        given(gameRepository.findById(GameFixture.GAME_ID)).willReturn(Optional.of(game));
        given(boardService.findByGameId(GameFixture.GAME_ID)).willReturn(Optional.of(board));
        given(boardService.applyMove(board, 4, CROSS)).willReturn(updatedBoard);
        given(gameRulesService.isWin(updatedBoard, CROSS, 4)).willReturn(false);
        given(gameRulesService.isDraw(updatedBoard)).willReturn(false);
        given(gameRepository.update(any(Game.class))).willAnswer(inv -> inv.getArgument(0));

        GameSnapshot snapshot = gameService.makeMove(GameFixture.GAME_ID, GameFixture.moveRequest(CROSS, 4));

        assertThat(snapshot.game().getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(snapshot.game().getCurrentTurn()).isEqualTo(NOUGHT);
        assertThat(snapshot.board().getCells()).isEqualTo("----X----");
    }

    @Test
    void given_winningMove_when_makeMove_then_returnsWinStatusAndWinner() {
        Game game = GameFixture.inProgressGame();
        Board board = GameFixture.boardWithCells("XX-OO----");
        Board updatedBoard = GameFixture.boardWithCells("XXXOO----");

        given(gameRepository.findById(GameFixture.GAME_ID)).willReturn(Optional.of(game));
        given(boardService.findByGameId(GameFixture.GAME_ID)).willReturn(Optional.of(board));
        given(boardService.applyMove(board, 2, CROSS)).willReturn(updatedBoard);
        given(gameRulesService.isWin(updatedBoard, CROSS, 2)).willReturn(true);
        given(gameRepository.update(any(Game.class))).willAnswer(inv -> inv.getArgument(0));

        GameSnapshot snapshot = gameService.makeMove(GameFixture.GAME_ID, GameFixture.moveRequest(CROSS, 2));

        assertThat(snapshot.game().getStatus()).isEqualTo(GameStatus.WIN);
        assertThat(snapshot.game().getWinner()).isEqualTo(CROSS);
        assertThat(snapshot.game().getCurrentTurn()).isNull();
    }

    @Test
    void given_drawingMove_when_makeMove_then_returnsDrawnStatus() {
        Game game = GameFixture.inProgressGame();
        Board board = GameFixture.boardWithCells("XXOOOXXO-");
        Board updatedBoard = GameFixture.boardWithCells("XXOOOXXOX");

        given(gameRepository.findById(GameFixture.GAME_ID)).willReturn(Optional.of(game));
        given(boardService.findByGameId(GameFixture.GAME_ID)).willReturn(Optional.of(board));
        given(boardService.applyMove(board, 8, CROSS)).willReturn(updatedBoard);
        given(gameRulesService.isWin(updatedBoard, CROSS, 8)).willReturn(false);
        given(gameRulesService.isDraw(updatedBoard)).willReturn(true);
        given(gameRepository.update(any(Game.class))).willAnswer(inv -> inv.getArgument(0));

        GameSnapshot snapshot = gameService.makeMove(GameFixture.GAME_ID, GameFixture.moveRequest(CROSS, 8));

        assertThat(snapshot.game().getStatus()).isEqualTo(GameStatus.DRAWN);
        assertThat(snapshot.game().getWinner()).isNull();
        assertThat(snapshot.game().getCurrentTurn()).isNull();
    }
}
