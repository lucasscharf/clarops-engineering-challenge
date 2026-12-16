# Answer 13 and decision "We limited the size of the event to 1MB": a body of 1,048,577 bytes is
# rejected with 413.
POST http://localhost:8080/events
Content-Type: application/json
file,fixtures/payload-too-large.json;
HTTP 413

# The same body sent chunked, without Content-Length, is also rejected.
POST http://localhost:8080/events
Content-Type: application/json
Transfer-Encoding: chunked
file,fixtures/payload-too-large.json;
HTTP 413

# Answer 13: the rejected events are not counted, so the trace of the fixture was never created.
GET http://localhost:8080/traces/trace-payload-too-large/status
HTTP 404
