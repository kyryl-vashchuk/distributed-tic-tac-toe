package com.tictactoe.gameengine.game.repository;

import com.tictactoe.gameengine.game.model.Game;

import java.util.Optional;
import java.util.UUID;

public interface GameRepository {

    Game create(Game game);

    Game update(Game game);

    Optional<Game> findById(UUID id);
}
