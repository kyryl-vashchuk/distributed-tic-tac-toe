package com.tictactoe.gamesession.gameengine.dto;

import java.util.UUID;

public record BoardState(UUID id, UUID gameId, String cells) {
}
