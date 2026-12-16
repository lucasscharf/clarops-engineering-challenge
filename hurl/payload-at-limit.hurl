# Decision "We limited the size of the event to 1MB": a body of exactly 1,048,576 bytes is accepted.
# The fixture has a fixed traceId, so the trace keeps the events of earlier runs and only the
# response code and the traceId are asserted.
POST http://localhost:8080/events
Content-Type: application/json
file,fixtures/payload-at-limit.json;
HTTP 200
[Asserts]
jsonpath "$.traceId" == "trace-payload-at-limit"

# The same body sent chunked, without Content-Length, is also accepted.
POST http://localhost:8080/events
Content-Type: application/json
Transfer-Encoding: chunked
file,fixtures/payload-at-limit.json;
HTTP 200
[Asserts]
jsonpath "$.traceId" == "trace-payload-at-limit"
