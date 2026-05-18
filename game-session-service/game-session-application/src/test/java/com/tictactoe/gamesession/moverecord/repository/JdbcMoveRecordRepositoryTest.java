package com.tictactoe.gamesession.moverecord.repository;

import com.github.database.rider.core.api.configuration.DBUnit;
import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.core.api.dataset.ExpectedDataSet;
import com.github.database.rider.spring.api.DBRider;
import com.tictactoe.gamesession.PostgresIntegrationTest;
import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.moverecord.model.MoveRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DBUnit(schema = "public", caseSensitiveTableNames = true)
@DBRider
@SpringBootTest
class JdbcMoveRecordRepositoryTest extends PostgresIntegrationTest {

    static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID MOVE_ID = UUID.fromString("00000000-0000-0000-0000-000000000010");

    @Autowired
    MoveRecordRepository repository;

    @Test
    @DataSet(value = "datasets/session_in_progress.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/move_record_created.yml", ignoreCols = {"id", "created_at", "version"})
    void create_persistsMoveRecord() {
        MoveRecord record = MoveRecord.builder()
                .id(MOVE_ID)
                .sessionId(SESSION_ID)
                .gameId(GAME_ID)
                .moveNumber(1)
                .playerName("Ada X")
                .cell(CellSymbol.CROSS)
                .position(4)
                .resultStatus(GameStatus.IN_PROGRESS)
                .boardCellsBeforeMove("---------")
                .boardCellsAfterMove("----X----")
                .build();

        repository.create(record);
    }

    @Test
    @DataSet(value = "datasets/session_with_moves.yml", cleanBefore = true)
    void findBySessionId_whenMovesExist_returnsOrderedList() {
        List<MoveRecord> moves = repository.findBySessionId(SESSION_ID);

        assertThat(moves).hasSize(1);
        MoveRecord move = moves.get(0);
        assertThat(move.getSessionId()).isEqualTo(SESSION_ID);
        assertThat(move.getMoveNumber()).isEqualTo(1);
        assertThat(move.getPlayerName()).isEqualTo("Ada X");
        assertThat(move.getCell()).isEqualTo(CellSymbol.CROSS);
        assertThat(move.getPosition()).isEqualTo(4);
        assertThat(move.getBoardCellsBeforeMove()).isEqualTo("---------");
        assertThat(move.getBoardCellsAfterMove()).isEqualTo("----X----");
    }

    @Test
    @DataSet(value = "datasets/session_in_progress.yml", cleanBefore = true)
    void findBySessionId_whenNoMoves_returnsEmptyList() {
        List<MoveRecord> moves = repository.findBySessionId(SESSION_ID);

        assertThat(moves).isEmpty();
    }
}
