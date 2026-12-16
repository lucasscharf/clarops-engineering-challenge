# Answer 6 and decision "A final event ignores the next expected event": a final first event completes
# the trace, and its next expected event and TTL are dropped.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120,
  "finalEvent": true
}
HTTP 200
[Captures]
trace_id: jsonpath "$.traceId"
[Asserts]
jsonpath "$.status" == "COMPLETED"
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 1

GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "COMPLETED"
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 1
