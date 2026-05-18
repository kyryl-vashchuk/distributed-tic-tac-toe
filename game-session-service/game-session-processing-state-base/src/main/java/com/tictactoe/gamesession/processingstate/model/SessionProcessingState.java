package com.tictactoe.gamesession.processingstate.model;

import com.tictactoe.gamesession.common.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
public class SessionProcessingState extends BaseModel {
    private UUID sessionId;
    private boolean takenForProcessing;
    private Instant takenForProcessingAt;
    private Instant availableForProcessingAt;
    private int processingAttempts;
}
