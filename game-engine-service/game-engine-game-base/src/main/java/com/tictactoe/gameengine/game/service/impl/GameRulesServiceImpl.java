package com.tictactoe.gameengine.game.service.impl;

import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.game.service.GameRulesService;
import org.springframework.stereotype.Service;

@Service
public class GameRulesServiceImpl implements GameRulesService {

    private static final int[][] WIN_LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    /**
     * For each position, the indices into WIN_LINES that pass through it.
     * Allows win-check to inspect only relevant lines instead of all 8.
     */
    private static final int[][] WIN_LINES_BY_POSITION = {
            {0, 3, 6},      // pos 0
            {0, 4},         // pos 1
            {0, 5, 7},      // pos 2
            {1, 3},         // pos 3
            {1, 4, 6, 7},   // pos 4
            {1, 5},         // pos 5
            {2, 3, 7},      // pos 6
            {2, 4},         // pos 7
            {2, 5, 6}       // pos 8
    };

    @Override
    public boolean isWin(Board board, CellSymbol cell, int position) {
        char mark = cell.getSymbolAsChar();
        String cells = board.getCells();
        for (int lineIdx : WIN_LINES_BY_POSITION[position]) {
            int[] line = WIN_LINES[lineIdx];
            if (cells.charAt(line[0]) == mark
                && cells.charAt(line[1]) == mark
                && cells.charAt(line[2]) == mark) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isDraw(Board board) {
        return board.getCells().indexOf(CellSymbol.EMPTY.getSymbolAsChar()) == -1;
    }
}
