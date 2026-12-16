package com.clara.challenge.trace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TraceStateMachineTest {

  private static final String TRACE_ID = "trace-123";
  private static final OffsetDateTime FIRST_OCCURRED_AT =
      OffsetDateTime.parse("2026-06-15T10:00:00Z");
  private static final OffsetDateTime NEXT_OCCURRED_AT =
      OffsetDateTime.parse("2026-06-15T10:01:00Z");
  private static final Instant RECEIVED_AT = Instant.parse("2026-06-15T10:00:01Z");
  private static final long TTL_SECONDS = 120;
  private static final Instant DEADLINE = RECEIVED_AT.plusSeconds(TTL_SECONDS);
  private static final Instant A_YEAR_LATER = RECEIVED_AT.plus(Duration.ofDays(365));

  private final TraceStateMachine stateMachine = new TraceStateMachine();

  @Nested
  @DisplayName("start")
  class Start {

    // README "First Event" and answer 4: the deadline is the receipt time plus the TTL.
    @Test
    @DisplayName(
        "Given a new trace, when the first event defines a next event and a TTL, then the trace"
            + " waits for that event until the receipt time plus the TTL")
    void shouldWaitForNextEvent_WhenFirstEventDefinesNextEventAndTtl() {
      EventRequest event =
          firstEvent("APPLICATION_RECEIVED", EventResult.SUCCESS, "RULES_EVALUATED", TTL_SECONDS);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              FIRST_OCCURRED_AT,
              "RULES_EVALUATED",
              DEADLINE,
              1));
    }

    // README "First Event": no next expected event and not final leaves the trace STARTED.
    @Test
    @DisplayName(
        "Given a new trace, when the first event has no next event and is not final, then the trace"
            + " is started")
    void shouldStart_WhenFirstEventHasNoNextEventAndIsNotFinal() {
      EventRequest event = firstEvent("APPLICATION_RECEIVED", EventResult.SUCCESS, null, null);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.STARTED,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              FIRST_OCCURRED_AT,
              null,
              null,
              1));
    }

    // README "First Event" and answer 6: a final first event completes the trace.
    @Test
    @DisplayName("Given a new trace, when the first event is final, then the trace is completed")
    void shouldComplete_WhenFirstEventIsFinal() {
      EventRequest event =
          finalEvent(FIRST_OCCURRED_AT, "APPLICATION_RECEIVED", EventResult.SUCCESS, null, null);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.COMPLETED,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              FIRST_OCCURRED_AT,
              null,
              null,
              1));
    }

    // Decision "A final event ignores the next expected event".
    @Test
    @DisplayName(
        "Given a new trace, when the first event is final and defines a next event, then the trace"
            + " is completed without a next event")
    void shouldDropNextEvent_WhenFirstEventIsFinalAndDefinesNextEvent() {
      EventRequest event =
          finalEvent(
              FIRST_OCCURRED_AT,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              "RULES_EVALUATED",
              TTL_SECONDS);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.COMPLETED,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              FIRST_OCCURRED_AT,
              null,
              null,
              1));
    }

    // Answer 11: without a TTL the trace waits with no deadline.
    @Test
    @DisplayName(
        "Given a new trace, when the first event defines a next event without a TTL, then the trace"
            + " waits with no deadline")
    void shouldWaitWithoutDeadline_WhenNextEventHasNoTtl() {
      EventRequest event =
          firstEvent("APPLICATION_RECEIVED", EventResult.SUCCESS, "RULES_EVALUATED", null);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              FIRST_OCCURRED_AT,
              "RULES_EVALUATED",
              null,
              1));
    }

    // Decision "A TTL without a next expected event is accepted".
    @Test
    @DisplayName(
        "Given a new trace, when the first event defines a TTL without a next event, then the trace"
            + " is started and the TTL is ignored")
    void shouldStartAndIgnoreTtl_WhenFirstEventHasTtlWithoutNextEvent() {
      EventRequest event =
          firstEvent("APPLICATION_RECEIVED", EventResult.SUCCESS, null, TTL_SECONDS);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.STARTED,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              FIRST_OCCURRED_AT,
              null,
              null,
              1));
    }

    // Answer 7: an ERROR result does not change the trace status.
    @Test
    @DisplayName(
        "Given a new trace, when the first event has result ERROR and defines a next event, then"
            + " the trace waits with an error result")
    void shouldWaitWithErrorResult_WhenErrorEventDefinesNextEvent() {
      EventRequest event =
          firstEvent("APPLICATION_RECEIVED", EventResult.ERROR, "RULES_EVALUATED", TTL_SECONDS);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "APPLICATION_RECEIVED",
              EventResult.ERROR,
              FIRST_OCCURRED_AT,
              "RULES_EVALUATED",
              DEADLINE,
              1));
    }

    // Answer 4: the deadline counts from the receipt time, not from occurredAt.
    @Test
    @DisplayName(
        "Given a new trace, when the first event occurred an hour before it was received, then the"
            + " deadline counts from the receipt time")
    void shouldCountTtlFromReceipt_WhenEventOccurredAnHourEarlier() {
      OffsetDateTime anHourEarlier = FIRST_OCCURRED_AT.minusHours(1);
      EventRequest event =
          event(
              anHourEarlier,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              "RULES_EVALUATED",
              TTL_SECONDS,
              false);

      TraceState state = stateMachine.start(event, RECEIVED_AT);

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              anHourEarlier,
              "RULES_EVALUATED",
              DEADLINE,
              1));
    }
  }

  @Nested
  @DisplayName("apply")
  class Apply {

    // README "Expected Event Arrives" and answer 4: the new deadline counts from this receipt.
    @Test
    @DisplayName(
        "Given a waiting trace, when the expected event arrives before the deadline and defines"
            + " another event, then the trace waits for the new event")
    void shouldWaitForNewEvent_WhenExpectedEventArrivesBeforeDeadline() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      Instant beforeDeadline = DEADLINE.minusSeconds(1);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, "DECISION_MADE", 60L);

      stateMachine.apply(state, event, beforeDeadline);

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "RULES_EVALUATED",
              EventResult.SUCCESS,
              NEXT_OCCURRED_AT,
              "DECISION_MADE",
              beforeDeadline.plusSeconds(60),
              2));
    }

    // README "Event Result": a flow may complete with a final event whose result is ERROR.
    @Test
    @DisplayName(
        "Given a waiting trace, when the expected event is final with result ERROR, then the trace"
            + " is completed with an error result")
    void shouldCompleteWithErrorResult_WhenExpectedFinalEventHasErrorResult() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event =
          finalEvent(NEXT_OCCURRED_AT, "RULES_EVALUATED", EventResult.ERROR, null, null);

      stateMachine.apply(state, event, DEADLINE.minusSeconds(1));

      assertState(
          state,
          state(
              TraceStatus.COMPLETED,
              "RULES_EVALUATED",
              EventResult.ERROR,
              NEXT_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Decision "A final event ignores the next expected event".
    @Test
    @DisplayName(
        "Given a waiting trace, when the expected event is final and defines a next event, then the"
            + " trace is completed without a next event")
    void shouldDropNextEvent_WhenExpectedFinalEventDefinesNextEvent() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event =
          finalEvent(
              NEXT_OCCURRED_AT, "RULES_EVALUATED", EventResult.SUCCESS, "DECISION_MADE", 60L);

      stateMachine.apply(state, event, DEADLINE.minusSeconds(1));

      assertState(
          state,
          state(
              TraceStatus.COMPLETED,
              "RULES_EVALUATED",
              EventResult.SUCCESS,
              NEXT_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Decision "WAITING_OTHER_EVENT also covers a trace with no expected event".
    @Test
    @DisplayName(
        "Given a waiting trace, when the expected event arrives without a next event and is not"
            + " final, then the trace waits for any other event")
    void shouldWaitForAnyEvent_WhenExpectedEventDefinesNoNextEvent() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, null);

      stateMachine.apply(state, event, DEADLINE.minusSeconds(1));

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "RULES_EVALUATED",
              EventResult.SUCCESS,
              NEXT_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Decisions "A TTL without a next expected event is accepted" and "WAITING_OTHER_EVENT also
    // covers a trace with no expected event".
    @Test
    @DisplayName(
        "Given a waiting trace, when the expected event defines a TTL without a next event, then"
            + " the trace waits for any other event and the TTL is ignored")
    void shouldWaitForAnyEventAndIgnoreTtl_WhenExpectedEventHasTtlWithoutNextEvent() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, 60L);

      stateMachine.apply(state, event, DEADLINE.minusSeconds(1));

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "RULES_EVALUATED",
              EventResult.SUCCESS,
              NEXT_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Decision "WAITING_OTHER_EVENT also covers a trace with no expected event".
    @Test
    @DisplayName(
        "Given a trace waiting with no expected event, when any event arrives, then it is accepted"
            + " and the trace keeps waiting for any other event")
    void shouldAcceptAnyEvent_WhenWaitingWithNoExpectedEvent() {
      TraceState state = waitingFor(null, null);
      EventRequest event = nextEvent("DECISION_MADE", EventResult.SUCCESS, null, null);

      stateMachine.apply(state, event, A_YEAR_LATER);

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "DECISION_MADE",
              EventResult.SUCCESS,
              NEXT_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Answer 11 and decision "WAITING_OTHER_EVENT also covers a trace with no expected event".
    @Test
    @DisplayName(
        "Given a started trace, when any event arrives, then it is accepted and the trace waits for"
            + " any other event")
    void shouldAcceptAnyEvent_WhenTraceIsStarted() {
      TraceState state = existing(TraceStatus.STARTED, EventResult.SUCCESS, null, null);
      EventRequest event = nextEvent("DECISION_MADE", EventResult.SUCCESS, null, null);

      stateMachine.apply(state, event, RECEIVED_AT.plusSeconds(1));

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "DECISION_MADE",
              EventResult.SUCCESS,
              NEXT_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Answer 11: without a deadline the trace waits for the expected event with no time limit.
    @Test
    @DisplayName(
        "Given a trace waiting with no deadline, when the expected event arrives a year later, then"
            + " it is accepted")
    void shouldAcceptExpectedEvent_WhenWaitingWithNoDeadline() {
      TraceState state = waitingFor("RULES_EVALUATED", null);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, null);

      stateMachine.apply(state, event, A_YEAR_LATER);

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "RULES_EVALUATED",
              EventResult.SUCCESS,
              NEXT_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Answer 1: a repeated eventId is accepted as a normal event.
    @Test
    @DisplayName(
        "Given a started trace, when its first event is sent again with the same eventId, then it"
            + " is accepted and counted as a new event")
    void shouldCountRepeatedEvent_WhenSameEventIsSentAgain() {
      TraceState state = existing(TraceStatus.STARTED, EventResult.SUCCESS, null, null);
      EventRequest repeated = firstEvent("APPLICATION_RECEIVED", EventResult.SUCCESS, null, null);

      stateMachine.apply(state, repeated, RECEIVED_AT.plusSeconds(1));

      assertState(
          state,
          state(
              TraceStatus.WAITING_OTHER_EVENT,
              "APPLICATION_RECEIVED",
              EventResult.SUCCESS,
              FIRST_OCCURRED_AT,
              null,
              null,
              2));
    }

    // Answer 7: after an ERROR event that defines a next event, further events are rejected and
    // not counted, even the expected one.
    @Test
    @DisplayName(
        "Given a trace waiting after an event with result ERROR, when the expected event arrives"
            + " before the deadline, then it is rejected and the trace is unchanged")
    void shouldRejectAndKeepState_WhenTraceWaitsAfterErrorEvent() {
      TraceState state =
          existing(TraceStatus.WAITING_OTHER_EVENT, EventResult.ERROR, "RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, null);

      assertThatThrownBy(() -> stateMachine.apply(state, event, DEADLINE.minusSeconds(1)))
          .isInstanceOf(EventConflictException.class);

      assertState(
          state,
          existing(
              TraceStatus.WAITING_OTHER_EVENT, EventResult.ERROR, "RULES_EVALUATED", DEADLINE));
    }

    // Answers 2 and 15: an event other than the expected one is rejected and not saved.
    @Test
    @DisplayName(
        "Given a waiting trace, when an event other than the expected one arrives before the"
            + " deadline, then it is rejected and the trace is unchanged")
    void shouldRejectAndKeepState_WhenEventIsNotTheExpectedOne() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("DECISION_MADE", EventResult.SUCCESS, null, null);

      assertThatThrownBy(() -> stateMachine.apply(state, event, DEADLINE.minusSeconds(1)))
          .isInstanceOf(EventConflictException.class);

      assertState(state, waitingFor("RULES_EVALUATED", DEADLINE));
    }

    // Answer 14: the TTL is exclusive, so the expected event at the deadline is already late.
    @Test
    @DisplayName(
        "Given a waiting trace, when the expected event arrives exactly at the deadline, then it is"
            + " rejected and the trace expires with an error result")
    void shouldRejectAndExpire_WhenExpectedEventArrivesExactlyAtDeadline() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, null);

      assertThatThrownBy(() -> stateMachine.apply(state, event, DEADLINE))
          .isInstanceOf(EventConflictException.class);

      assertState(state, expired("RULES_EVALUATED", DEADLINE));
    }

    // Answers 3 and 15: the late expected event is rejected, and the trace expires with ERROR.
    @Test
    @DisplayName(
        "Given a waiting trace, when the expected event arrives after the deadline, then it is"
            + " rejected and the trace expires with an error result")
    void shouldRejectAndExpire_WhenExpectedEventArrivesAfterDeadline() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, null);

      assertThatThrownBy(() -> stateMachine.apply(state, event, DEADLINE.plusSeconds(1)))
          .isInstanceOf(EventConflictException.class);

      assertState(state, expired("RULES_EVALUATED", DEADLINE));
    }

    // Answer 15 and decision "An expired trace rejects every event with 409": after the deadline
    // any event expires the trace, not only the expected one.
    @Test
    @DisplayName(
        "Given a waiting trace, when an unexpected event arrives after the deadline, then it is"
            + " rejected and the trace expires with an error result")
    void shouldRejectAndExpire_WhenUnexpectedEventArrivesAfterDeadline() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("DECISION_MADE", EventResult.SUCCESS, null, null);

      assertThatThrownBy(() -> stateMachine.apply(state, event, DEADLINE.plusSeconds(1)))
          .isInstanceOf(EventConflictException.class);

      assertState(state, expired("RULES_EVALUATED", DEADLINE));
    }

    // Decision "An expired trace rejects every event with 409".
    @Test
    @DisplayName(
        "Given an expired trace, when the event it was waiting for arrives, then it is rejected and"
            + " the trace is unchanged")
    void shouldRejectAndKeepState_WhenTraceHasExpired() {
      TraceState state = expired("RULES_EVALUATED", DEADLINE);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, null);

      assertThatThrownBy(() -> stateMachine.apply(state, event, DEADLINE.plusSeconds(10)))
          .isInstanceOf(EventConflictException.class);

      assertState(state, expired("RULES_EVALUATED", DEADLINE));
    }

    // Answer 5: a completed trace does not accept more events.
    @Test
    @DisplayName(
        "Given a completed trace, when another event arrives, then it is rejected and the trace is"
            + " unchanged")
    void shouldRejectAndKeepState_WhenTraceIsCompleted() {
      TraceState state = existing(TraceStatus.COMPLETED, EventResult.SUCCESS, null, null);
      EventRequest event = nextEvent("RULES_EVALUATED", EventResult.SUCCESS, null, null);

      assertThatThrownBy(() -> stateMachine.apply(state, event, RECEIVED_AT.plusSeconds(1)))
          .isInstanceOf(EventConflictException.class);

      assertState(state, existing(TraceStatus.COMPLETED, EventResult.SUCCESS, null, null));
    }
  }

  @Nested
  @DisplayName("statusAt")
  class StatusAt {

    // README "Trace Statuses": the TTL has not expired yet.
    @Test
    @DisplayName(
        "Given a waiting trace, when the status is read before the deadline, then it is waiting for"
            + " the other event")
    void shouldReportWaiting_WhenDeadlineHasNotPassed() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);

      TraceStatus status = stateMachine.statusAt(state, DEADLINE.minusSeconds(1));

      assertThat(status).isEqualTo(TraceStatus.WAITING_OTHER_EVENT);
    }

    // Answer 14: the TTL is exclusive.
    @Test
    @DisplayName(
        "Given a waiting trace, when the status is read exactly at the deadline, then the TTL has"
            + " expired")
    void shouldReportExpired_WhenNowIsExactlyTheDeadline() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);

      TraceStatus status = stateMachine.statusAt(state, DEADLINE);

      assertThat(status).isEqualTo(TraceStatus.TTL_EXPIRED_FOR_EVENT);
    }

    // README "TTL Expiration": the expected event did not arrive before the deadline.
    @Test
    @DisplayName(
        "Given a waiting trace, when the status is read after the deadline, then the TTL has"
            + " expired")
    void shouldReportExpired_WhenDeadlineHasPassed() {
      TraceState state = waitingFor("RULES_EVALUATED", DEADLINE);

      TraceStatus status = stateMachine.statusAt(state, DEADLINE.plusSeconds(1));

      assertThat(status).isEqualTo(TraceStatus.TTL_EXPIRED_FOR_EVENT);
    }

    // Answer 11: without a deadline the trace never expires.
    @Test
    @DisplayName(
        "Given a trace waiting with no deadline, when the status is read a year later, then it is"
            + " still waiting")
    void shouldReportWaiting_WhenThereIsNoDeadline() {
      TraceState state = waitingFor("RULES_EVALUATED", null);

      TraceStatus status = stateMachine.statusAt(state, A_YEAR_LATER);

      assertThat(status).isEqualTo(TraceStatus.WAITING_OTHER_EVENT);
    }

    // Decision "WAITING_OTHER_EVENT also covers a trace with no expected event".
    @Test
    @DisplayName(
        "Given a trace waiting with no expected event, when the status is read a year later, then"
            + " it is still waiting")
    void shouldReportWaiting_WhenThereIsNoExpectedEvent() {
      TraceState state = waitingFor(null, null);

      TraceStatus status = stateMachine.statusAt(state, A_YEAR_LATER);

      assertThat(status).isEqualTo(TraceStatus.WAITING_OTHER_EVENT);
    }

    // README "Final Event": a completed trace is not reported as expired.
    @Test
    @DisplayName(
        "Given a completed trace, when the status is read a year later, then it is completed and"
            + " not expired")
    void shouldReportCompleted_WhenTraceIsCompleted() {
      TraceState state = existing(TraceStatus.COMPLETED, EventResult.SUCCESS, null, null);

      TraceStatus status = stateMachine.statusAt(state, A_YEAR_LATER);

      assertThat(status).isEqualTo(TraceStatus.COMPLETED);
    }

    // README "Trace Statuses": a started trace has no deadline to expire.
    @Test
    @DisplayName("Given a started trace, when the status is read a year later, then it is started")
    void shouldReportStarted_WhenTraceIsStarted() {
      TraceState state = existing(TraceStatus.STARTED, EventResult.SUCCESS, null, null);

      TraceStatus status = stateMachine.statusAt(state, A_YEAR_LATER);

      assertThat(status).isEqualTo(TraceStatus.STARTED);
    }

    // Answer 3: the expiration recorded by a late event stays.
    @Test
    @DisplayName(
        "Given a trace expired by a late event, when the status is read, then it is still expired")
    void shouldReportExpired_WhenExpirationWasRecorded() {
      TraceState state = expired("RULES_EVALUATED", DEADLINE);

      TraceStatus status = stateMachine.statusAt(state, A_YEAR_LATER);

      assertThat(status).isEqualTo(TraceStatus.TTL_EXPIRED_FOR_EVENT);
    }
  }

  private static void assertState(TraceState actual, TraceState expected) {
    assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
  }

  private static EventRequest firstEvent(
      String eventName, EventResult result, String nextExpectedEvent, Long ttlSeconds) {
    return event(FIRST_OCCURRED_AT, eventName, result, nextExpectedEvent, ttlSeconds, false);
  }

  private static EventRequest nextEvent(
      String eventName, EventResult result, String nextExpectedEvent, Long ttlSeconds) {
    return event(NEXT_OCCURRED_AT, eventName, result, nextExpectedEvent, ttlSeconds, false);
  }

  private static EventRequest finalEvent(
      OffsetDateTime occurredAt,
      String eventName,
      EventResult result,
      String nextExpectedEvent,
      Long ttlSeconds) {
    return event(occurredAt, eventName, result, nextExpectedEvent, ttlSeconds, true);
  }

  private static EventRequest event(
      OffsetDateTime occurredAt,
      String eventName,
      EventResult result,
      String nextExpectedEvent,
      Long ttlSeconds,
      boolean finalEvent) {
    return new EventRequest(
        "evt-001",
        TRACE_ID,
        eventName,
        result,
        occurredAt,
        nextExpectedEvent,
        ttlSeconds,
        finalEvent,
        null);
  }

  // The state left by a first event APPLICATION_RECEIVED that occurred at FIRST_OCCURRED_AT.
  private static TraceState existing(
      TraceStatus status, EventResult result, String nextExpectedEvent, Instant deadline) {
    return state(
        status, "APPLICATION_RECEIVED", result, FIRST_OCCURRED_AT, nextExpectedEvent, deadline, 1);
  }

  private static TraceState waitingFor(String nextExpectedEvent, Instant deadline) {
    return existing(
        TraceStatus.WAITING_OTHER_EVENT, EventResult.SUCCESS, nextExpectedEvent, deadline);
  }

  private static TraceState expired(String nextExpectedEvent, Instant deadline) {
    return existing(
        TraceStatus.TTL_EXPIRED_FOR_EVENT, EventResult.ERROR, nextExpectedEvent, deadline);
  }

  private static TraceState state(
      TraceStatus status,
      String lastEventName,
      EventResult lastEventResult,
      OffsetDateTime occurredAt,
      String nextExpectedEvent,
      Instant nextExpectedBefore,
      long eventsReceived) {
    TraceState state = new TraceState();
    state.setTraceId(TRACE_ID);
    state.setLastEventName(lastEventName);
    state.setSuccess(lastEventResult == EventResult.SUCCESS);
    state.setOccurredAt(occurredAt.toInstant());
    state.setStatus(status);
    state.setNextExpectedEvent(nextExpectedEvent);
    state.setNextExpectedBefore(nextExpectedBefore);
    state.setEventsReceived(eventsReceived);
    return state;
  }
}
