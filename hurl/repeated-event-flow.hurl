POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z"
}
HTTP 200
[Captures]
trace_id: jsonpath "$.traceId"

# Answer 1: a repeated eventId is accepted as a normal event.
# The repeated eventId is built from the captured traceId, so it is new on every run.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{trace_id}}",
  "traceId": "{{trace_id}}",
  "eventName": "RULES_EVALUATED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:01:00Z"
}
HTTP 200
[Asserts]
jsonpath "$.eventsReceived" == 2

POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{trace_id}}",
  "traceId": "{{trace_id}}",
  "eventName": "RULES_EVALUATED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:01:00Z"
}
HTTP 200
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.lastEventName" == "RULES_EVALUATED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:01:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 3
