package com.tictactoe.gameengine.rest.dto.response;

import lombok.Data;

@Data
public class BoardStateResponse {

    private String id;
    private String gameId;
    private String cells;
}
