package com.tictactoe.gameengine.game.service.impl;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.board.service.BoardService;
import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.common.utils.CommonGenerator;
import com.tictactoe.gameengine.game.dto.MakeMoveRequest;
import com.tictactoe.gameengine.game.exception.GameNotFoundException;
import com.tictactoe.gameengine.game.model.Game;
import com.tictactoe.gameengine.game.model.GameSnapshot;
import com.tictactoe.gameengine.game.model.GameStatus;
import com.tictactoe.gameengine.game.repository.GameRepository;
import com.tictactoe.gameengine.game.service.GameMoveValidator;
import com.tictactoe.gameengine.game.service.GameRulesService;
import com.tictactoe.gameengine.game.service.GameService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    private final CommonGenerator generator;
    private final GameRepository gameRepository;
    private final BoardService boardService;
    private final GameMoveValidator moveValidator;
    private final GameRulesService gameRulesService;

    @Transactional
    @Override
    public GameSnapshot createGame(@Nullable UUID gameId) {
        UUID resolvedGameId = gameId == null ? generator.uuid() : gameId;
        Game game = gameRepository.create(buildInitGame(resolvedGameId));
        Board board = boardService.createForGame(game.getId());
        log.info("Game created: gameId={}", game.getId());
        return new GameSnapshot(game, board);
    }

    @Override
    public GameSnapshot getGame(UUID gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException("Game not found: " + gameId));
        Board board = boardService.findByGameId(gameId)
                .orElseThrow(() -> new GameNotFoundException("Board not found for game: " + gameId));
        return new GameSnapshot(game, board);
    }

    @Transactional
    @Override
    public GameSnapshot makeMove(UUID gameId, MakeMoveRequest request) {
        GameSnapshot snapshot = getGame(gameId);
        moveValidator.validate(snapshot.game(), snapshot.board(), request);

        Board updatedBoard = boardService.applyMove(snapshot.board(), request.position(), request.cell());
        Game updatedGame = resolveGameState(snapshot.game(), updatedBoard, request.cell(), request.position());

        log.info("Move applied: gameId={}, cell={}, position={}, status={}",
                updatedGame.getId(), request.cell(), request.position(), updatedGame.getStatus());
        return new GameSnapshot(updatedGame, updatedBoard);
    }

    private Game resolveGameState(Game game, Board board, CellSymbol cell, int position) {
        if (gameRulesService.isWin(board, cell, position)) {
            applyWin(game, cell);
        } else if (gameRulesService.isDraw(board)) {
            applyDraw(game);
        } else {
            applyNextTurn(game, cell);
        }
        return gameRepository.update(game);
    }

    private void applyWin(Game game, CellSymbol winner) {
        game.setStatus(GameStatus.WIN);
        game.setWinner(winner);
        game.setCurrentTurn(null);
        log.info("Game won: gameId={}, winner={}", game.getId(), winner);
    }

    private void applyDraw(Game game) {
        game.setStatus(GameStatus.DRAWN);
        game.setCurrentTurn(null);
        log.info("Game drawn: gameId={}", game.getId());
    }

    private void applyNextTurn(Game game, CellSymbol cell) {
        game.setCurrentTurn(cell == CellSymbol.CROSS ? CellSymbol.NOUGHT : CellSymbol.CROSS);
    }

    private Game buildInitGame(UUID gameId) {
        return Game.builder()
                .id(gameId)
                .status(GameStatus.IN_PROGRESS)
                .currentTurn(CellSymbol.CROSS)
                .build();
    }
}
