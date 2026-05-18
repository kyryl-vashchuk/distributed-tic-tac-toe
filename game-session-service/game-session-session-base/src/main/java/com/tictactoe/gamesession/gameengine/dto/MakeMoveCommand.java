package com.tictactoe.gamesession.gameengine.dto;

import com.tictactoe.gamesession.common.model.CellSymbol;

public record MakeMoveCommand(CellSymbol cell, int position) {
}
