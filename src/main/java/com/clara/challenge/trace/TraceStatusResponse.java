package com.clara.challenge.trace;

import java.time.Instant;

public record TraceStatusResponse(
    String traceId,
    TraceStatus status,
    String lastEventName,
    EventResult lastEventResult,
    Instant lastEventOccurredAt,
    String nextExpectedEvent,
    Instant nextExpectedBefore,
    long eventsReceived) {}
