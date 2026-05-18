package com.tictactoe.gamesession.gameengine.client;

import com.tictactoe.gamesession.gameengine.dto.GameEngineSnapshot;
import com.tictactoe.gamesession.gameengine.dto.MakeMoveCommand;

import java.util.UUID;

public interface GameEngineClient {
    GameEngineSnapshot createGame();

    GameEngineSnapshot createGame(UUID gameId);

    GameEngineSnapshot getGame(UUID gameId);

    GameEngineSnapshot makeMove(UUID gameId, MakeMoveCommand command);
}
