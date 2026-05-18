package com.tictactoe.gamesession.moverecord.service.impl;

import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.common.utils.CommonGenerator;
import com.tictactoe.gamesession.moverecord.model.MoveRecord;
import com.tictactoe.gamesession.moverecord.repository.MoveRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static com.tictactoe.gamesession.common.model.CellSymbol.CROSS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MoveRecordServiceImplTest {

    private static final UUID MOVE_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    @Mock
    CommonGenerator generator;
    @Mock
    MoveRecordRepository moveRecordRepository;
    @InjectMocks
    MoveRecordServiceImpl service;

    @Test
    void given_boardBeforeMove_when_recordMove_then_generatesMoveNumberFromOccupiedCells() {
        given(generator.uuid()).willReturn(MOVE_ID);
        given(moveRecordRepository.create(any(MoveRecord.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        MoveRecord result = service.recordMove(
                SESSION_ID,
                GAME_ID,
                "Ada X",
                CROSS,
                8,
                "XO-X-----",
                GameStatus.IN_PROGRESS,
                "XO-X----X");

        assertThat(result.getId()).isEqualTo(MOVE_ID);
        assertThat(result.getMoveNumber()).isEqualTo(4);
        assertThat(result.getPlayerName()).isEqualTo("Ada X");
        assertThat(result.getBoardCellsBeforeMove()).isEqualTo("XO-X-----");
        assertThat(result.getBoardCellsAfterMove()).isEqualTo("XO-X----X");
    }

    @Test
    void given_sessionId_when_findBySessionId_then_delegatesToRepository() {
        List<MoveRecord> records = List.of(MoveRecord.builder().id(MOVE_ID).build());
        given(moveRecordRepository.findBySessionId(SESSION_ID)).willReturn(records);

        List<MoveRecord> result = service.findBySessionId(SESSION_ID);

        assertThat(result).isSameAs(records);
        verify(moveRecordRepository).findBySessionId(SESSION_ID);
    }

    @Test
    void given_recordMove_when_called_then_persistsGeneratedRecord() {
        given(generator.uuid()).willReturn(MOVE_ID);
        given(moveRecordRepository.create(any(MoveRecord.class)))
                .willAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<MoveRecord> captor = ArgumentCaptor.forClass(MoveRecord.class);

        service.recordMove(
                SESSION_ID,
                GAME_ID,
                "Ada X",
                CROSS,
                4,
                "---------",
                GameStatus.IN_PROGRESS,
                "----X----");

        verify(moveRecordRepository).create(captor.capture());
        MoveRecord record = captor.getValue();
        assertThat(record.getId()).isEqualTo(MOVE_ID);
        assertThat(record.getSessionId()).isEqualTo(SESSION_ID);
        assertThat(record.getGameId()).isEqualTo(GAME_ID);
        assertThat(record.getMoveNumber()).isEqualTo(1);
        assertThat(record.getCell()).isEqualTo(CROSS);
        assertThat(record.getPosition()).isEqualTo(4);
    }
}
