package com.clara.challenge.trace;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TraceStatus {
  STARTED("S"),
  WAITING_OTHER_EVENT("W"),
  TTL_EXPIRED_FOR_EVENT("E"),
  COMPLETED("C");

  // Value stored in the CHAR(1) status column of trace_state.
  @EnumeratedValue private final String code;
}
