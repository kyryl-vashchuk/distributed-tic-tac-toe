package com.tictactoe.gamesession.gameengine.exception;

import lombok.Getter;

@Getter
public class GameEngineClientException extends RuntimeException {

    private final int statusCode;
    private final boolean retryable;

    public GameEngineClientException(String message, int statusCode, boolean retryable, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.retryable = retryable;
    }
}
