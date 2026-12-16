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
deadline: jsonpath "$.nextExpectedBefore"

# Answer 2: an event different from the expected one, before the deadline, gets 409.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "{{trace_id}}",
  "eventName": "DECISION_MADE",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:01:00Z"
}
HTTP 409

# Answer 15: the rejected event is not saved.
GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == "RULES_EVALUATED"
jsonpath "$.nextExpectedBefore" == "{{deadline}}"
jsonpath "$.eventsReceived" == 1
