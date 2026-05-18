package com.tictactoe.gamesession.gameengine.dto;

import lombok.Data;

@Data
public class GameEngineSnapshotDto {
    private GameStateDto game;
    private BoardStateDto board;
}
