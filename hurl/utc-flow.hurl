# Answer 12 and decision "Dates are returned in UTC": an occurredAt with another offset is returned in UTC.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T07:00:00-03:00",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120
}
HTTP 200
[Captures]
trace_id: jsonpath "$.traceId"
[Asserts]
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedBefore" endsWith "Z"

GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedBefore" endsWith "Z"
