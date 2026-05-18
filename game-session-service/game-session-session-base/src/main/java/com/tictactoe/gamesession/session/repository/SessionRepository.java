package com.tictactoe.gamesession.session.repository;

import com.tictactoe.gamesession.session.model.GameSession;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository {
    GameSession create(GameSession session);

    GameSession update(GameSession session);

    Optional<GameSession> findById(UUID id);

    List<GameSession> findAll();
}
