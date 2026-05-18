package com.tictactoe.gameengine.common.utils;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class CommonGenerator {

    public UUID uuid() {
        return UUID.randomUUID();
    }

    public Instant now() {
        return Instant.now();
    }
}
