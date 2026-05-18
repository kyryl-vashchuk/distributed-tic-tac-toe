package com.tictactoe.gameengine.rest.dto.request;

import com.tictactoe.gameengine.common.model.CellSymbol;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MakeMoveHttpRequest {

    @NotNull
    private CellSymbol cell;

    private int position;
}
