package com.tictactoe.gameengine.game.dto;

import com.tictactoe.gameengine.common.model.CellSymbol;

public record MakeMoveRequest(CellSymbol cell, int position) {}
