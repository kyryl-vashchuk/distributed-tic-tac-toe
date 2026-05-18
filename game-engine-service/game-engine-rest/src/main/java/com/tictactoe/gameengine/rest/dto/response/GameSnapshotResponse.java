package com.tictactoe.gameengine.rest.dto.response;

import lombok.Data;

@Data
public class GameSnapshotResponse {

    private GameStateResponse game;
    private BoardStateResponse board;
}
