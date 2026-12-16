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
[Asserts]
jsonpath "$.status" == "STARTED"

# Decision "WAITING_OTHER_EVENT also covers a trace with no expected event": a later event with no next
# event and not final leaves the trace waiting for any other event, with no deadline.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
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
jsonpath "$.eventsReceived" == 2

# Answer 11: with no expected event, any event is accepted.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "{{trace_id}}",
  "eventName": "DECISION_MADE",
  "result": "ERROR",
  "occurredAt": "2026-06-15T10:02:00Z"
}
HTTP 200
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.lastEventName" == "DECISION_MADE"
jsonpath "$.lastEventResult" == "ERROR"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:02:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 3

GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.lastEventName" == "DECISION_MADE"
jsonpath "$.lastEventResult" == "ERROR"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:02:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 3
