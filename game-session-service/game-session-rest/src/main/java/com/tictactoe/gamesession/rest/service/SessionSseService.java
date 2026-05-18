package com.tictactoe.gamesession.rest.service;

import com.tictactoe.gamesession.session.event.SessionChangedEvent;
import com.tictactoe.gamesession.rest.dto.SessionEventResponse;
import com.tictactoe.gamesession.rest.mapper.SessionMapper;
import com.tictactoe.gamesession.moverecord.service.MoveRecordService;
import com.tictactoe.gamesession.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionSseService {

    private static final long SSE_TIMEOUT_MILLIS = 0L;
    private static final String SESSION_EVENT = "session";

    private final SessionService sessionService;
    private final MoveRecordService moveRecordService;
    private final SessionMapper sessionMapper;
    private final ConcurrentHashMap<UUID, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(UUID sessionId) {
        sessionService.getSession(sessionId);
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MILLIS);
        emitters.computeIfAbsent(sessionId, ignored -> new CopyOnWriteArrayList<>()).add(emitter);
        emitter.onCompletion(() -> remove(sessionId, emitter));
        emitter.onTimeout(() -> remove(sessionId, emitter));
        emitter.onError(error -> remove(sessionId, emitter));
        send(sessionId, emitter);
        return emitter;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onSessionChanged(SessionChangedEvent event) {
        List<SseEmitter> sessionEmitters = emitters.get(event.sessionId());
        if (sessionEmitters == null || sessionEmitters.isEmpty()) {
            return;
        }
        for (SseEmitter emitter : sessionEmitters) {
            send(event.sessionId(), emitter);
        }
    }

    private void send(UUID sessionId, SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event()
                    .name(SESSION_EVENT)
                    .data(toEvent(sessionId)));
        } catch (IOException | IllegalStateException e) {
            log.debug("Removing closed SSE emitter: sessionId={}", sessionId, e);
            remove(sessionId, emitter);
        }
    }

    private SessionEventResponse toEvent(UUID sessionId) {
        return SessionEventResponse.builder()
                .session(sessionMapper.toResponse(sessionService.getSession(sessionId)))
                .moveHistory(sessionMapper.toMoveHistoryResponse(
                        sessionId,
                        moveRecordService.findBySessionId(sessionId)))
                .build();
    }

    private void remove(UUID sessionId, SseEmitter emitter) {
        List<SseEmitter> sessionEmitters = emitters.get(sessionId);
        if (sessionEmitters == null) {
            return;
        }
        sessionEmitters.remove(emitter);
        if (sessionEmitters.isEmpty()) {
            emitters.remove(sessionId);
        }
    }
}
