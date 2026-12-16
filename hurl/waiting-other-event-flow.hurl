# README "First Event": a next expected event with a TTL moves the trace to WAITING_OTHER_EVENT.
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
  "finalEvent": false
}
HTTP 200
[Captures]
trace_id: jsonpath "$.traceId"
first_deadline: jsonpath "$.nextExpectedBefore"
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == "RULES_EVALUATED"
jsonpath "$.nextExpectedBefore" isIsoDate
jsonpath "$.eventsReceived" == 1

# README "Expected Event Arrives": the expected event can define another expected event, with a new deadline.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "{{trace_id}}",
  "eventName": "RULES_EVALUATED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:01:00Z",
  "nextExpectedEvent": "DECISION_MADE",
  "nextEventTtlSeconds": 60,
  "finalEvent": false
}
HTTP 200
[Captures]
second_deadline: jsonpath "$.nextExpectedBefore"
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.lastEventName" == "RULES_EVALUATED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:01:00Z"
jsonpath "$.nextExpectedEvent" == "DECISION_MADE"
jsonpath "$.nextExpectedBefore" isIsoDate
jsonpath "$.nextExpectedBefore" != "{{first_deadline}}"
jsonpath "$.eventsReceived" == 2

GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "WAITING_OTHER_EVENT"
jsonpath "$.lastEventName" == "RULES_EVALUATED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:01:00Z"
jsonpath "$.nextExpectedEvent" == "DECISION_MADE"
jsonpath "$.nextExpectedBefore" == "{{second_deadline}}"
jsonpath "$.eventsReceived" == 2
