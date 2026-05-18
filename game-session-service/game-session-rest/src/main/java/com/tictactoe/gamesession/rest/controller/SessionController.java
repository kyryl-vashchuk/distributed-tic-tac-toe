package com.tictactoe.gamesession.rest.controller;

import com.tictactoe.gamesession.rest.dto.SessionResponse;
import com.tictactoe.gamesession.rest.mapper.SessionMapper;
import com.tictactoe.gamesession.rest.service.SessionSseService;
import com.tictactoe.gamesession.moverecord.service.MoveRecordService;
import com.tictactoe.gamesession.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;
    private final MoveRecordService moveRecordService;
    private final SessionMapper sessionMapper;
    private final SessionSseService sessionSseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse createSession() {
        return sessionMapper.toResponse(sessionService.createSession());
    }

    @GetMapping
    public List<SessionResponse> getSessions() {
        return sessionMapper.toResponses(sessionService.getSessions());
    }

    @GetMapping("/{sessionId}")
    public SessionResponse getSession(@PathVariable("sessionId") UUID sessionId) {
        return sessionMapper.toResponse(
                sessionService.getSession(sessionId),
                moveRecordService.findBySessionId(sessionId));
    }

    @PostMapping("/{sessionId}/simulate")
    public SessionResponse simulate(@PathVariable("sessionId") UUID sessionId) {
        return sessionMapper.toResponse(sessionService.requestSimulation(sessionId));
    }

    @GetMapping("/{sessionId}/events")
    public SseEmitter events(@PathVariable("sessionId") UUID sessionId) {
        return sessionSseService.subscribe(sessionId);
    }
}
