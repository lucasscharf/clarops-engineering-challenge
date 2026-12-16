# README "First Event": a first event with no next expected event and not final leaves the trace STARTED.
# finalEvent is not sent: the contract makes it optional, with default false.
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
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 1

# Decision "POST /events returns 200 with the trace status": GET returns the same state.
GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "STARTED"
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == null
jsonpath "$.nextExpectedBefore" == null
jsonpath "$.eventsReceived" == 1
