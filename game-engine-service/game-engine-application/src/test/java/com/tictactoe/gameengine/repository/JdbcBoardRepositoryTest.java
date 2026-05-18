package com.tictactoe.gameengine.repository;

import com.github.database.rider.core.api.configuration.DBUnit;
import com.github.database.rider.core.api.dataset.DataSet;
import com.github.database.rider.core.api.dataset.ExpectedDataSet;
import com.github.database.rider.spring.api.DBRider;
import com.tictactoe.gameengine.PostgresIntegrationTest;
import com.tictactoe.gameengine.board.model.Board;
import com.tictactoe.gameengine.board.repository.BoardRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DBUnit(schema = "public", caseSensitiveTableNames = true)
@DBRider
@SpringBootTest
class JdbcBoardRepositoryTest extends PostgresIntegrationTest {

    static final UUID GAME_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID BOARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Autowired
    BoardRepository repository;

    @Test
    @DataSet(value = "datasets/game_in_progress.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/board_created.yml", ignoreCols = {"created_at", "last_updated_at", "version"})
    void create_persistsBoard() {
        Board board = Board.builder()
                .id(BOARD_ID)
                .gameId(GAME_ID)
                .cells("---------")
                .build();

        repository.create(board);
    }

    @Test
    @DataSet(value = "datasets/game_with_board.yml", cleanBefore = true)
    void findByGameId_whenExists_returnsBoard() {
        Optional<Board> result = repository.findByGameId(GAME_ID);

        assertThat(result).isPresent();
        Board board = result.get();
        assertThat(board.getId()).isEqualTo(BOARD_ID);
        assertThat(board.getGameId()).isEqualTo(GAME_ID);
        assertThat(board.getCells()).isEqualTo("---------");
    }

    @Test
    @DataSet(value = "datasets/empty.yml", cleanBefore = true)
    void findByGameId_whenNotFound_returnsEmpty() {
        Optional<Board> result = repository.findByGameId(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    @DataSet(value = "datasets/game_with_board.yml", cleanBefore = true)
    @ExpectedDataSet(value = "datasets/expected/board_updated.yml", ignoreCols = {"created_at", "last_updated_at", "version"})
    void update_persistsCellsChange() {
        Board board = repository.findByGameId(GAME_ID).orElseThrow();
        board.setCells("X--------");

        repository.update(board);
    }
}
