package com.tictactoe.gamesession.gameengine.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class BoardStateDto {
    private UUID id;
    private UUID gameId;
    private String cells;
}
