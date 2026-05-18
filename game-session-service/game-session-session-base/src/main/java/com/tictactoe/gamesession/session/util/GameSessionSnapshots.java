package com.tictactoe.gamesession.session.util;

import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshot;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.session.model.SessionStatus;

public final class GameSessionSnapshots {

    private GameSessionSnapshots() {
    }

    public static void apply(GameSession session, GameEngineSnapshot snapshot) {
        session.setCurrentTurn(snapshot.game().currentTurn());
        session.setGameStatus(snapshot.game().status());
        session.setWinner(snapshot.game().winner());
        session.setBoardCells(snapshot.board().cells());
    }

    public static boolean hasSameBoard(GameSession session, GameEngineSnapshot snapshot) {
        return session.getBoardCells().equals(snapshot.board().cells());
    }

    public static boolean isFinished(GameSession session) {
        return session.getStatus() == SessionStatus.COMPLETED
                || session.getGameStatus() != GameStatus.IN_PROGRESS;
    }
}
