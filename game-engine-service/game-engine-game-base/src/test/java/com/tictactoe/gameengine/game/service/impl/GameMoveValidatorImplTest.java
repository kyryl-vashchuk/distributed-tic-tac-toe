package com.tictactoe.gameengine.game.service.impl;

import com.tictactoe.gameengine.game.fixture.GameFixture;
import com.tictactoe.gameengine.game.exception.InvalidMoveException;
import org.junit.jupiter.api.Test;

import static com.tictactoe.gameengine.common.model.CellSymbol.*;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameMoveValidatorImplTest {

    private final GameMoveValidatorImpl validator = new GameMoveValidatorImpl();

    @Test
    void given_nullCell_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.inProgressGame(), GameFixture.emptyBoard(), GameFixture.moveRequest(null, 0)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_emptyCell_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.inProgressGame(), GameFixture.emptyBoard(), GameFixture.moveRequest(EMPTY, 0)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_gameAlreadyWon_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.wonGame(CROSS), GameFixture.emptyBoard(), GameFixture.moveRequest(CROSS, 0)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_gameDrawn_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.drawnGame(), GameFixture.emptyBoard(), GameFixture.moveRequest(CROSS, 0)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_wrongTurn_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.inProgressGame(), GameFixture.emptyBoard(), GameFixture.moveRequest(NOUGHT, 0)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_negativePosition_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.inProgressGame(), GameFixture.emptyBoard(), GameFixture.moveRequest(CROSS, -1)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_positionBeyondBoardBounds_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.inProgressGame(), GameFixture.emptyBoard(), GameFixture.moveRequest(CROSS, 9)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_alreadyOccupiedCell_when_validate_then_throwsInvalidMoveException() {
        assertThatThrownBy(() -> validator.validate(
                GameFixture.inProgressGame(), GameFixture.boardWithCells("X--------"), GameFixture.moveRequest(CROSS, 0)))
                .isInstanceOf(InvalidMoveException.class);
    }

    @Test
    void given_validMove_when_validate_then_noExceptionThrown() {
        assertThatNoException().isThrownBy(() -> validator.validate(
                GameFixture.inProgressGame(), GameFixture.emptyBoard(), GameFixture.moveRequest(CROSS, 4)));
    }
}
