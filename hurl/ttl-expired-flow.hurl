# README "TTL Expiration": the expected event does not arrive before the deadline.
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
[Asserts]
jsonpath "$.status" == "WAITING_OTHER_EVENT"

# The TTL counts from the time the service received the event (answer 4), so the test waits past it.
# With no late event, the result stays SUCCESS (API example "Expected event that did not arrive in time").
GET http://localhost:8080/traces/{{trace_id}}/status
[Options]
delay: 3000ms
HTTP 200
[Asserts]
jsonpath "$.traceId" == "{{trace_id}}"
jsonpath "$.status" == "TTL_EXPIRED_FOR_EVENT"
jsonpath "$.lastEventName" == "APPLICATION_RECEIVED"
jsonpath "$.lastEventResult" == "SUCCESS"
jsonpath "$.lastEventOccurredAt" == "2026-06-15T10:00:00Z"
jsonpath "$.nextExpectedEvent" == "RULES_EVALUATED"
jsonpath "$.nextExpectedBefore" == "{{deadline}}"
jsonpath "$.eventsReceived" == 1
