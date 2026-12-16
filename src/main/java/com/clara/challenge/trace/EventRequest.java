package com.clara.challenge.trace;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.Map;

public record EventRequest(
    @NotBlank String eventId,
    // Decision "Text fields are limited to 255 characters": the sizes match the VARCHAR(255)
    // columns of trace_state.
    @NotBlank @Size(max = 255) String traceId,
    @NotBlank @Size(max = 255) String eventName,
    @NotNull EventResult result,
    @NotNull OffsetDateTime occurredAt,
    @Size(max = 255) String nextExpectedEvent,
    @Positive Long nextEventTtlSeconds,
    // Boolean instead of boolean: Jackson 3 rejects a missing primitive, and the contract makes the
    // field optional with default false.
    Boolean finalEvent,
    // Accepted to honor the contract but not stored (answer 8).
    Map<String, Object> metadata) {

  public EventRequest {
    if (finalEvent == null) {
      finalEvent = false;
    }
  }
}
