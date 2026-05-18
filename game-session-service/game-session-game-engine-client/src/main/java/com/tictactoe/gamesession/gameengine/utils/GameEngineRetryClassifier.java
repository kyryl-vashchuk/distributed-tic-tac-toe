package com.tictactoe.gamesession.gameengine.utils;

import lombok.experimental.UtilityClass;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;

@UtilityClass
public class GameEngineRetryClassifier {

    public boolean isRetryable(Throwable throwable) {
        if (throwable instanceof ResourceAccessException) {
            return true;
        }
        if (throwable instanceof HttpStatusCodeException statusException) {
            HttpStatusCode status = statusException.getStatusCode();
            return status.is5xxServerError()
                   || status == HttpStatus.REQUEST_TIMEOUT
                   || status == HttpStatus.TOO_MANY_REQUESTS;
        }
        return false;
    }
}
