package com.clara.challenge.trace;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(schema = "clarops_challenge_schema", name = "trace_state")
public class TraceState {

  @Id
  @Column(name = "trace_id")
  private String traceId;

  @Column(name = "last_event_name", nullable = false)
  private String lastEventName;

  @Column(name = "success", nullable = false)
  private boolean success;

  @Column(name = "occurred_at", nullable = false)
  private Instant occurredAt;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 1)
  private TraceStatus status;

  @Column(name = "next_expected_event")
  private String nextExpectedEvent;

  @Column(name = "next_expected_before")
  private Instant nextExpectedBefore;

  @Column(name = "events_received", nullable = false)
  private long eventsReceived;
}
