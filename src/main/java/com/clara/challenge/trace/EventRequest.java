package com.clara.challenge.trace;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.Map;

public record EventRequest(
    @NotBlank String eventId,
    @NotBlank String traceId,
    @NotBlank String eventName,
    @NotNull EventResult result,
    @NotNull OffsetDateTime occurredAt,
    String nextExpectedEvent,
    Long nextEventTtlSeconds,
    boolean finalEvent,
    // Accepted to honor the contract but not stored (answer 8).
    Map<String, Object> metadata) {}
