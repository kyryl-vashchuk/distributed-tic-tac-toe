package com.tictactoe.gamesession.gameengine.exception;

public class GameEngineInvalidMoveException extends RuntimeException {
    public GameEngineInvalidMoveException(String message, Throwable cause) {
        super(message, cause);
    }
}
