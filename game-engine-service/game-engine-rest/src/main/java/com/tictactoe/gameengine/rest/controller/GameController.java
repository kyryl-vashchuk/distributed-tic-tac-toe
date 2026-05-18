package com.tictactoe.gameengine.rest.controller;

import com.tictactoe.gameengine.game.dto.MakeMoveRequest;
import com.tictactoe.gameengine.game.model.GameSnapshot;
import com.tictactoe.gameengine.game.service.GameService;
import com.tictactoe.gameengine.rest.dto.request.MakeMoveHttpRequest;
import com.tictactoe.gameengine.rest.dto.response.GameSnapshotResponse;
import com.tictactoe.gameengine.rest.mapper.GameRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;
    private final GameRestMapper gameRestMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameSnapshotResponse createGame(@RequestParam(value = "gameId", required = false) UUID gameId) {
        GameSnapshot gameSnapshot = gameService.createGame(gameId);
        return gameRestMapper.toResponse(gameSnapshot);
    }

    @GetMapping("/{gameId}")
    public GameSnapshotResponse getGame(@PathVariable("gameId") UUID gameId) {
        GameSnapshot gameSnapshot = gameService.getGame(gameId);
        return gameRestMapper.toResponse(gameSnapshot);
    }

    @PostMapping("/{gameId}/move")
    public GameSnapshotResponse makeMove(@PathVariable("gameId") UUID gameId,
                                         @Valid @RequestBody MakeMoveHttpRequest httpRequest) {
        MakeMoveRequest request = gameRestMapper.toDomainRequest(httpRequest);
        GameSnapshot gameSnapshot = gameService.makeMove(gameId, request);
        return gameRestMapper.toResponse(gameSnapshot);
    }
}
