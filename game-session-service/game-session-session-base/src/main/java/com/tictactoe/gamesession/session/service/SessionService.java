package com.tictactoe.gamesession.session.service;

import com.tictactoe.gamesession.session.model.GameSession;

import java.util.List;
import java.util.UUID;

public interface SessionService {
    GameSession createSession();

    GameSession getSession(UUID sessionId);

    List<GameSession> getSessions();

    GameSession requestSimulation(UUID sessionId);

    void processNextMove(UUID sessionId);

    void failSession(UUID sessionId);
}
