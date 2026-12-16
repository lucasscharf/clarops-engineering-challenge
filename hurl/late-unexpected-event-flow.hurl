POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 2
}
HTTP 200
[Captures]
trace_id: jsonpath "$.traceId"
deadline: jsonpath "$.nextExpectedBefore"

# Answer 15 and decision "An expired trace rejects every event with 409": after the deadline, an event
# other than the expected one also gets 409 and expires the trace with ERROR.
POST http://localhost:8080/events
Content-Type: application/json
[Options]
delay: 3000ms
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "{{trace_id}}",
  "eventName": "DECISION_MADE",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:03Z"
}
HTTP 409

GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "TTL_EXPIRED_FOR_EVENT"
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "ERROR"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == "RULES_EVALUATED"
jsonpath "$.nextExpectedBefore" == "{{deadline}}"
jsonpath "$.eventsReceived" == 1
