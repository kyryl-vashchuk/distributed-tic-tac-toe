package com.tictactoe.gameengine.game.service.impl;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.game.exception.InvalidMoveException;
import com.tictactoe.gameengine.game.dto.MakeMoveRequest;
import com.tictactoe.gameengine.game.model.Game;
import com.tictactoe.gameengine.game.model.GameStatus;
import com.tictactoe.gameengine.game.service.GameMoveValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GameMoveValidatorImpl implements GameMoveValidator {

    public void validate(Game game, Board board, MakeMoveRequest request) {
        validatePlayerCell(request.cell());
        validateGameInProgress(game);
        validateTurn(game, request.cell());
        validatePositionBounds(request.position(), board);
        validateCellEmpty(board, request.position());
    }

    private void validatePlayerCell(CellSymbol cell) {
        if (cell == null || !cell.isPlayer()) {
            throw new InvalidMoveException("Cannot make a move with symbol: " + cell);
        }
    }

    private void validateGameInProgress(Game game) {
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            throw new InvalidMoveException("Game is not in progress, current status: " + game.getStatus());
        }
    }

    private void validateTurn(Game game, CellSymbol cell) {
        if (game.getCurrentTurn() != cell) {
            throw new InvalidMoveException("It is not " + cell + "'s turn, current turn: " + game.getCurrentTurn());
        }
    }

    private void validatePositionBounds(int position, Board board) {
        int totalCells = board.getCells().length();
        if (position < 0 || position >= totalCells) {
            throw new InvalidMoveException("Position " + position + " is out of bounds [0, " + (totalCells - 1) + "]");
        }
    }

    private void validateCellEmpty(Board board, int position) {
        if (board.getCells().charAt(position) != CellSymbol.EMPTY.getSymbolAsChar()) {
            throw new InvalidMoveException("Cell at position " + position + " is already occupied");
        }
    }
}
