package com.tictactoe.gamesession.session.service;

import java.util.UUID;

public interface SessionMoveService {
    void executeNextMove(UUID sessionId);
}
