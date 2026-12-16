package com.clara.challenge.trace;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class TraceStateMachine {

  public TraceState start(EventRequest event, Instant receivedAt) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  public void apply(TraceState state, EventRequest event, Instant receivedAt) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  public TraceStatus statusAt(TraceState state, Instant now) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
