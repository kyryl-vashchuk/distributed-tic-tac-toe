package com.tictactoe.gamesession.gameengine.dto;

import com.tictactoe.gamesession.common.model.CellSymbol;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MakeMoveRequest {
    private CellSymbol cell;
    private int position;
}
