# Answer 10: an unknown traceId returns 404.
GET http://localhost:8080/traces/unknown-{{newUuid}}/status
HTTP 404
