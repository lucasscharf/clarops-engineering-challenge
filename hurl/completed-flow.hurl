POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 200
[Captures]
trace_id: jsonpath "$.traceId"

# README "Final Event" and "Event Result": a final event with result ERROR completes the trace.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "{{trace_id}}",
  "eventName": "RULES_EVALUATED",
  "result": "ERROR",
  "occurredAt": "2026-06-15T10:01:00Z",
  "finalEvent": true
}
HTTP 200
[Asserts]
jsonpath "$.status" == "COMPLETED"
jsonpath "$.lastEventName" == "RULES_EVALUATED"
jsonpath "$.lastEventResult" == "ERROR"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:01:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 2

GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "COMPLETED"
jsonpath "$.lastEventName" == "RULES_EVALUATED"
jsonpath "$.lastEventResult" == "ERROR"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:01:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 2

# Answer 5: a completed trace does not accept more events.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "{{trace_id}}",
  "eventName": "DECISION_MADE",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:02:00Z"
}
HTTP 409

# Answer 15: the rejected event is not saved.
GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "COMPLETED"
jsonpath "$.lastEventName" == "RULES_EVALUATED"
jsonpath "$.lastEventResult" == "ERROR"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:01:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 2
