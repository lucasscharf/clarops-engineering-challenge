# Answer 8: metadata is accepted but not stored, so it is not returned.
POST http://localhost:8080/events
Content-Type: application/json
{
  "eventId": "evt-{{newUuid}}",
  "traceId": "trace-{{newUuid}}",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "metadata": {
    "country": "MX",
    "entityId": "company-123",
    "attempts": 2,
    "tags": ["fictitious", "test"]
  }
}
HTTP 200
[Captures]
trace_id: jsonpath "$.traceId"
[Asserts]
jsonpath "$.status" == "STARTED"
jsonpath "$.metadata" not exists

GET http://localhost:8080/traces/{{trace_id}}/status
HTTP 200
[Asserts]
jsonpath "$.status" == "STARTED"
jsonpath "$.metadata" not exists
