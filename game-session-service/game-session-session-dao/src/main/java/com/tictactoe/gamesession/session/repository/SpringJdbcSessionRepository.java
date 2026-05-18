package com.tictactoe.gamesession.session.repository;

import com.tictactoe.gamesession.session.entity.SessionEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface SpringJdbcSessionRepository extends CrudRepository<SessionEntity, UUID> {

    List<SessionEntity> findAllByOrderByCreatedAtDesc();
}
