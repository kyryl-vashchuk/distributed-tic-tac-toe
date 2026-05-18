package com.tictactoe.gameengine.board.repository;

import com.tictactoe.gameengine.board.mapper.BoardEntityMapper;
import com.tictactoe.gameengine.board.model.Board;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JdbcBoardRepository implements BoardRepository {

    private final SpringJdbcBoardRepository springRepo;
    private final BoardEntityMapper mapper;

    @Override
    public Board create(Board board) {
        return mapper.toModel(springRepo.save(mapper.toCreateEntity(board)));
    }

    @Override
    public Board update(Board board) {
        return mapper.toModel(springRepo.save(mapper.toUpdateEntity(board)));
    }

    @Override
    public Optional<Board> findByGameId(UUID gameId) {
        return springRepo.findByGameId(gameId).map(mapper::toModel);
    }
}
