package com.clara.challenge.trace;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class TraceStateMachine {

  public TraceState start(EventRequest event, Instant receivedAt) {
    TraceState state = new TraceState();
    state.setTraceId(event.traceId());
    applyEvent(state, event, receivedAt, TraceStatus.STARTED);
    state.setEventsReceived(1);
    return state;
  }

  public void apply(TraceState state, EventRequest event, Instant receivedAt) {
    switch (statusAt(state, receivedAt)) {
      case COMPLETED ->
          throw new EventConflictException("The trace is completed and accepts no more events");
      case TTL_EXPIRED_FOR_EVENT -> {
        // Answers 3 and 15: the event is rejected, but the expiration stays recorded because the
        // service commits this change before returning the 409 (noRollbackFor).
        state.setStatus(TraceStatus.TTL_EXPIRED_FOR_EVENT);
        state.setSuccess(false);
        throw new EventConflictException("The deadline for the expected event has passed");
      }
      case STARTED, WAITING_OTHER_EVENT -> rejectUnlessAccepted(state, event);
    }
    // The challenge defines STARTED only for the first event, so a later event without a next
    // expected event leaves the trace waiting for any other event (decision on
    // WAITING_OTHER_EVENT).
    applyEvent(state, event, receivedAt, TraceStatus.WAITING_OTHER_EVENT);
    state.setEventsReceived(state.getEventsReceived() + 1);
  }

  public TraceStatus statusAt(TraceState state, Instant now) {
    // Answer 14: the TTL is exclusive, so the trace is expired from the deadline instant on.
    if (state.getStatus() == TraceStatus.WAITING_OTHER_EVENT
        && state.getNextExpectedBefore() != null
        && !now.isBefore(state.getNextExpectedBefore())) {
      return TraceStatus.TTL_EXPIRED_FOR_EVENT;
    }
    return state.getStatus();
  }

  private static void rejectUnlessAccepted(TraceState state, EventRequest event) {
    // Answers 7 and 11: an event with result ERROR leaves the trace inconsistent, so it accepts no
    // more events.
    if (!state.isSuccess()) {
      throw new EventConflictException("The last event of the trace has result ERROR");
    }
    // Answer 11: with no expected event, any event is accepted.
    String expected = state.getNextExpectedEvent();
    if (expected != null && !expected.equals(event.eventName())) {
      throw new EventConflictException(
          "Expected event " + expected + ", received " + event.eventName());
    }
  }

  private static void applyEvent(
      TraceState state,
      EventRequest event,
      Instant receivedAt,
      TraceStatus statusWithoutNextEvent) {
    state.setLastEventName(event.eventName());
    state.setSuccess(event.result() == EventResult.SUCCESS);
    state.setOccurredAt(event.occurredAt().toInstant());

    if (event.finalEvent()) {
      // Decision "A final event ignores the next expected event".
      state.setStatus(TraceStatus.COMPLETED);
      state.setNextExpectedEvent(null);
      state.setNextExpectedBefore(null);
    } else if (event.nextExpectedEvent() != null) {
      state.setStatus(TraceStatus.WAITING_OTHER_EVENT);
      state.setNextExpectedEvent(event.nextExpectedEvent());
      state.setNextExpectedBefore(deadline(event, receivedAt));
    } else {
      // Decision "A TTL without a next expected event is accepted": with nothing to wait for, the
      // TTL is ignored.
      state.setStatus(statusWithoutNextEvent);
      state.setNextExpectedEvent(null);
      state.setNextExpectedBefore(null);
    }
  }

  // Answer 4: the TTL counts from the time the service received the event.
  private static Instant deadline(EventRequest event, Instant receivedAt) {
    Long ttlSeconds = event.nextEventTtlSeconds();
    return ttlSeconds == null ? null : receivedAt.plusSeconds(ttlSeconds);
  }
}
