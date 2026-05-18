package com.tictactoe.gameengine.game.fixture;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.game.dto.MakeMoveRequest;
import com.tictactoe.gameengine.game.model.Game;
import com.tictactoe.gameengine.game.model.GameStatus;

import java.util.UUID;

public class GameFixture {

    public static final UUID GAME_ID   = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static final UUID BOARD_ID  = UUID.fromString("00000000-0000-0000-0000-000000000002");
    public static final String EMPTY_CELLS = "---------";

    public static Game inProgressGame() {
        return Game.builder()
                .id(GAME_ID)
                .status(GameStatus.IN_PROGRESS)
                .currentTurn(CellSymbol.CROSS)
                .build();
    }

    public static Game wonGame(CellSymbol winner) {
        return Game.builder()
                .id(GAME_ID)
                .status(GameStatus.WIN)
                .winner(winner)
                .build();
    }

    public static Game drawnGame() {
        return Game.builder()
                .id(GAME_ID)
                .status(GameStatus.DRAWN)
                .build();
    }

    public static Board emptyBoard() {
        return Board.builder()
                .id(BOARD_ID)
                .gameId(GAME_ID)
                .cells(EMPTY_CELLS)
                .build();
    }

    public static Board boardWithCells(String cells) {
        return Board.builder()
                .id(BOARD_ID)
                .gameId(GAME_ID)
                .cells(cells)
                .build();
    }

    public static MakeMoveRequest moveRequest(CellSymbol cell, int position) {
        return new MakeMoveRequest(cell, position);
    }
}
