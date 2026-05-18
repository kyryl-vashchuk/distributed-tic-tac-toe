package com.tictactoe.gamesession.session.service.impl;

import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.session.service.GameMoveSelector;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RandomGameMoveSelector implements GameMoveSelector {

    private static final char EMPTY = CellSymbol.EMPTY.getSymbolAsChar();

    private final CommonGenerator generator;

    @Override
    public Optional<Integer> nextMove(String boardCells, CellSymbol cell) {
        List<Integer> availablePositions = availablePositions(boardCells);
        if (availablePositions.isEmpty()) {
            return Optional.empty();
        }
        int selectedIndex = generator.randomInt(0, availablePositions.size());
        return Optional.of(availablePositions.get(selectedIndex));
    }

    private List<Integer> availablePositions(String boardCells) {
        List<Integer> positions = new ArrayList<>();
        for (int position = 0; position < boardCells.length(); position++) {
            if (boardCells.charAt(position) == EMPTY) {
                positions.add(position);
            }
        }
        return positions;
    }
}
