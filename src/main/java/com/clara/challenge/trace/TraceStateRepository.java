package com.clara.challenge.trace;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TraceStateRepository extends JpaRepository<TraceState, String> {

  // SELECT ... FOR UPDATE on the trace row (answer 9).
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<TraceState> findForUpdateByTraceId(String traceId);

  // A new trace has no row to lock yet. With ON CONFLICT DO NOTHING, PostgreSQL makes a second
  // insert of the same trace wait for the first one and insert nothing, and the caller then locks
  // the row the first one created.
  @Modifying
  @Query(
      value =
          """
          INSERT INTO clarops_challenge_schema.trace_state (
              trace_id, last_event_name, success, occurred_at, status,
              next_expected_event, next_expected_before, events_received)
          VALUES (
              :traceId, :lastEventName, :success, :occurredAt, :status,
              :nextExpectedEvent, :nextExpectedBefore, :eventsReceived)
          ON CONFLICT (trace_id) DO NOTHING
          """,
      nativeQuery = true)
  int insertRowIfAbsent(
      @Param("traceId") String traceId,
      @Param("lastEventName") String lastEventName,
      @Param("success") boolean success,
      @Param("occurredAt") Instant occurredAt,
      @Param("status") String status,
      @Param("nextExpectedEvent") String nextExpectedEvent,
      @Param("nextExpectedBefore") Instant nextExpectedBefore,
      @Param("eventsReceived") long eventsReceived);

  default boolean insertIfAbsent(TraceState state) {
    return insertRowIfAbsent(
            state.getTraceId(),
            state.getLastEventName(),
            state.isSuccess(),
            state.getOccurredAt(),
            state.getStatus().getCode(),
            state.getNextExpectedEvent(),
            state.getNextExpectedBefore(),
            state.getEventsReceived())
        == 1;
  }
}
