package com.tictactoe.gameengine.board.fixture;

import com.tictactoe.gameengine.board.model.Board;

import java.util.UUID;

public class BoardFixture {

    public static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    public static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static final String EMPTY_CELLS = "---------";

    public static Board emptyBoard() {
        return Board.builder()
                .id(BOARD_ID)
                .gameId(GAME_ID)
                .cells(EMPTY_CELLS)
                .build();
    }
}
