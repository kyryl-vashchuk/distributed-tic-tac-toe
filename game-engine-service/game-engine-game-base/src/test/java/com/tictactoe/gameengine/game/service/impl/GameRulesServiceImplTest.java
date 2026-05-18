package com.tictactoe.gameengine.game.service.impl;

import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.game.fixture.GameFixture;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.tictactoe.gameengine.common.model.CellSymbol.CROSS;
import static com.tictactoe.gameengine.common.model.CellSymbol.NOUGHT;
import static org.assertj.core.api.Assertions.assertThat;

class GameRulesServiceImplTest {

    private final GameRulesServiceImpl service = new GameRulesServiceImpl();

    @ParameterizedTest
    @MethodSource("winCases")
    void isWin(String cells, CellSymbol symbol, int position, boolean expected) {
        assertThat(service.isWin(GameFixture.boardWithCells(cells), symbol, position))
                .isEqualTo(expected);
    }

    static Stream<Arguments> winCases() {
        return Stream.of(
                Arguments.of("---------", CROSS, 0, false),
                Arguments.of("XXX------", CROSS, 2, true),
                Arguments.of("---OOO---", NOUGHT, 5, true),
                Arguments.of("------XXX", CROSS, 6, true),
                Arguments.of("O--O--O--", NOUGHT, 6, true),
                Arguments.of("-X--X--X-", CROSS, 7, true),
                Arguments.of("X---X---X", CROSS, 8, true),
                Arguments.of("--O-O-O--", NOUGHT, 6, true),
                Arguments.of("XO-OX----", CROSS, 4, false)
        );
    }

    @ParameterizedTest
    @MethodSource("drawCases")
    void isDraw(String cells, boolean expected) {
        assertThat(service.isDraw(GameFixture.boardWithCells(cells)))
                .isEqualTo(expected);
    }

    static Stream<Arguments> drawCases() {
        return Stream.of(
                Arguments.of("---------", false),
                Arguments.of("XO-------", false),
                Arguments.of("XXOOOXXOX", true)
        );
    }
}
