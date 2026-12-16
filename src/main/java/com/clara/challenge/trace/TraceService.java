package com.clara.challenge.trace;

import java.time.Clock;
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
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Transactional(readOnly = true)
  public TraceStatusResponse getStatus(String traceId) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
