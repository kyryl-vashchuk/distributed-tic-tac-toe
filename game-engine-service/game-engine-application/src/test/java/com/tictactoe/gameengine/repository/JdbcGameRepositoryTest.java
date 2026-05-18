package com.tictactoe.gameengine.repository;

import com.github.database.rider.core.api.configuration.DBUnit;
import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.core.api.dataset.ExpectedDataSet;
import com.github.database.rider.spring.api.DBRider;
import com.tictactoe.gameengine.PostgresIntegrationTest;
import com.tictactoe.gameengine.common.model.CellSymbol;
import com.tictactoe.gameengine.game.model.Game;
import com.tictactoe.gameengine.game.model.GameStatus;
import com.tictactoe.gameengine.game.repository.GameRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DBUnit(schema = "public", caseSensitiveTableNames = true)
@DBRider
@SpringBootTest
class JdbcGameRepositoryTest extends PostgresIntegrationTest {

    static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Autowired
    GameRepository repository;

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/game_created.yml", ignoreCols = {"created_at", "last_updated_at", "version"})
    void create_persistsGame() {
        Game game = Game.builder()
                .id(GAME_ID)
                .status(GameStatus.IN_PROGRESS)
                .currentTurn(CellSymbol.CROSS)
                .build();

        repository.create(game);
    }

    @Test
    @DataSet(value = "datasets/game_in_progress.yml", cleanBefore = true)
    void findById_whenExists_returnsGame() {
        Optional<Game> result = repository.findById(GAME_ID);

        assertThat(result).isPresent();
        Game game = result.get();
        assertThat(game.getId()).isEqualTo(GAME_ID);
        assertThat(game.getStatus()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(game.getCurrentTurn()).isEqualTo(CellSymbol.CROSS);
        assertThat(game.getWinner()).isNull();
    }

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    void findById_whenNotFound_returnsEmpty() {
        Optional<Game> result = repository.findById(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    @DataSet(value = "datasets/game_in_progress.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/game_updated.yml", ignoreCols = {"created_at", "last_updated_at", "version"})
    void update_persistsStatusChange() {
        Game game = repository.findById(GAME_ID).orElseThrow();
        game.setStatus(GameStatus.WIN);
        game.setWinner(CellSymbol.CROSS);
        game.setCurrentTurn(null);

        repository.update(game);
    }
}
