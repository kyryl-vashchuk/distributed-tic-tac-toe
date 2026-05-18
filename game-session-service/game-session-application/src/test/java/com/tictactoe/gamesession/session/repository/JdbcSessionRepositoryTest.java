package com.tictactoe.gamesession.session.repository;

import com.github.database.rider.core.api.configuration.DBUnit;
import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.core.api.dataset.ExpectedDataSet;
import com.github.database.rider.spring.api.DBRider;
import com.tictactoe.gamesession.PostgresIntegrationTest;
import com.tictactoe.gamesession.common.model.CellSymbol;
import com.tictactoe.gamesession.common.model.GameStatus;
import com.tictactoe.gamesession.session.model.GameSession;
import com.tictactoe.gamesession.session.model.SessionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DBUnit(schema = "public", caseSensitiveTableNames = true)
@DBRider
@SpringBootTest
class JdbcSessionRepositoryTest extends PostgresIntegrationTest {

    static final UUID SESSION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Autowired
    SessionRepository repository;

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/session_created.yml", ignoreCols = {"created_at", "last_updated_at", "version"})
    void create_persistsSession() {
        GameSession session = GameSession.builder()
                .id(SESSION_ID)
                .gameId(GAME_ID)
                .playerCrossName("Ada X")
                .playerNoughtName("Linus O")
                .currentTurn(CellSymbol.CROSS)
                .status(SessionStatus.CREATED)
                .gameStatus(GameStatus.IN_PROGRESS)
                .boardCells("---------")
                .build();

        repository.create(session);
    }

    @Test
    @DataSet(value = "datasets/session_in_progress.yml", cleanBefore = true)
    void findById_whenExists_returnsSession() {
        Optional<GameSession> result = repository.findById(SESSION_ID);

        assertThat(result).isPresent();
        GameSession session = result.get();
        assertThat(session.getId()).isEqualTo(SESSION_ID);
        assertThat(session.getGameId()).isEqualTo(GAME_ID);
        assertThat(session.getStatus()).isEqualTo(SessionStatus.IN_PROGRESS);
        assertThat(session.getGameStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(session.getCurrentTurn()).isEqualTo(CellSymbol.CROSS);
        assertThat(session.getWinner()).isNull();
        assertThat(session.getBoardCells()).isEqualTo("---------");
    }

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    void findById_whenNotFound_returnsEmpty() {
        Optional<GameSession> result = repository.findById(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    @DataSet(value = "datasets/session_in_progress.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/session_updated.yml", ignoreCols = {"created_at", "last_updated_at", "version"})
    void update_persistsStatusAndStateChanges() {
        GameSession session = repository.findById(SESSION_ID).orElseThrow();
        session.setStatus(SessionStatus.COMPLETED);
        session.setGameStatus(GameStatus.WIN);
        session.setWinner(CellSymbol.CROSS);
        session.setCurrentTurn(null);
        session.setBoardCells("XXX------");

        repository.update(session);
    }
}
