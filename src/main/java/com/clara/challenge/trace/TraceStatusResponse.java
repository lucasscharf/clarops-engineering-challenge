package com.clara.challenge.trace;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;

// Decision "Dates are returned in UTC": the dates are written to the payload in UTC and truncated
// to seconds, as in the README examples. The stored values keep their full precision.
public record TraceStatusResponse(
    String traceId,
    TraceStatus status,
    String lastEventName,
    EventResult lastEventResult,
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "uuuu-MM-dd'T'HH:mm:ssX",
            timezone = "UTC")
        Instant lastEventOccurredAt,
    String nextExpectedEvent,
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "uuuu-MM-dd'T'HH:mm:ssX",
            timezone = "UTC")
        Instant nextExpectedBefore,
    long eventsReceived) {}
