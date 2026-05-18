package com.tictactoe.gamesession.session.event;

import java.util.UUID;

public record SessionChangedEvent(UUID sessionId) {
}
