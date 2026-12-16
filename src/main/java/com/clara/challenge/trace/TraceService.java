package com.clara.challenge.trace;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TraceService {

  private final TraceStateRepository repository;
  private final TraceStateMachine stateMachine;
  private final Clock clock;

  // A late expected event is rejected with 409 but its TTL_EXPIRED_FOR_EVENT update
  // must be committed (decision "The late-event update is committed before the 409").
  @Transactional(noRollbackFor = EventConflictException.class)
  public TraceStatusResponse registerEvent(EventRequest event) {
    Instant receivedAt = clock.instant();
    Optional<TraceState> existing = repository.findForUpdateByTraceId(event.traceId());
    if (existing.isEmpty()) {
      TraceState created = stateMachine.start(event, receivedAt);
      if (repository.insertIfAbsent(created)) {
        return toResponse(created, receivedAt);
      }
      existing = repository.findForUpdateByTraceId(event.traceId());
    }
    TraceState state = existing.orElseThrow();
    stateMachine.apply(state, event, receivedAt);
    return toResponse(state, receivedAt);
  }

  @Transactional(readOnly = true)
  public TraceStatusResponse getStatus(String traceId) {
    TraceState state =
        repository.findById(traceId).orElseThrow(() -> new TraceNotFoundException(traceId));
    return toResponse(state, clock.instant());
  }

  private TraceStatusResponse toResponse(TraceState state, Instant now) {
    return new TraceStatusResponse(
        state.getTraceId(),
        stateMachine.statusAt(state, now),
        state.getLastEventName(),
        state.isSuccess() ? EventResult.SUCCESS : EventResult.ERROR,
        state.getOccurredAt(),
        state.getNextExpectedEvent(),
        state.getNextExpectedBefore(),
        state.getEventsReceived());
  }
}
