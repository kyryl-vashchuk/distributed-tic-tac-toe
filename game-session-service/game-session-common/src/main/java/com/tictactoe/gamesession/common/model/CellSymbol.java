package com.tictactoe.gamesession.common.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CellSymbol {
    CROSS("X"),
    NOUGHT("O"),
    EMPTY("-");

    private final String symbol;

    public char getSymbolAsChar() {
        return symbol.charAt(0);
    }
}
