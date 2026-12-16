# README "Field Description": the required field eventId is missing.
POST http://localhost:8080/events
Content-Type: application/json
{
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# README "Field Description": the required field traceId is missing.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# README "Field Description": the required field eventName is missing.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# README "Field Description": the required field result is missing.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# README "Field Description": the required field occurredAt is missing.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# README "Field Description": result accepts only SUCCESS and ERROR.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "MAYBE",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# Decision "occurredAt must have a time zone offset".
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# Decision "nextEventTtlSeconds must be positive": a TTL of zero.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 0
}
HTTP 400

# Decision "nextEventTtlSeconds must be positive": a negative TTL.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": -1
}
HTTP 400

# Decision "Text fields are limited to 255 characters": traceId with 256 characters.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# Decision "Text fields are limited to 255 characters": eventName with 256 characters.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 400

# Decision "Text fields are limited to 255 characters": nextExpectedEvent with 256 characters.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
  "nextEventTtlSeconds": 120
}
HTTP 400
