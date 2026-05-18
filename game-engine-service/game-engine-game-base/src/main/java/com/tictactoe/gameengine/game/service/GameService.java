package com.tictactoe.gameengine.game.service;

import com.tictactoe.gameengine.game.dto.MakeMoveRequest;
import com.tictactoe.gameengine.game.model.GameSnapshot;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public interface GameService {

    GameSnapshot createGame(@Nullable UUID gameId);

    GameSnapshot getGame(UUID gameId);

    GameSnapshot makeMove(UUID gameId, MakeMoveRequest request);
}
