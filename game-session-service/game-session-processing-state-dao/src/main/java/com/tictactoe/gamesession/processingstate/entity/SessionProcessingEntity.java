package com.tictactoe.gamesession.processingstate.entity;

import com.tictactoe.gamesession.dao.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
@Table(SessionProcessingEntity.TABLE_NAME)
public class SessionProcessingEntity extends BaseEntity {

    public static final String TABLE_NAME = "session_processing";

    private UUID sessionId;
    private boolean takenForProcessing;
    private Instant takenForProcessingAt;
    private Instant availableForProcessingAt;
    private int processingAttempts;
}
