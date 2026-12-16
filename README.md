# Distributed Event Watchdog Challenge

## Context

In Clarops, some operational flows are distributed across multiple services. Each service may emit events when it completes an action. In many cases, after one event is received, another event is expected to arrive within a specific time window.

The goal of this challenge is to build a small service that receives distributed events, tracks the state of a flow by `traceId`, and reports whether the flow is started, waiting for another event, completed, or expired because an expected event did not arrive within the configured TTL.

This challenge is intentionally small in scope, but some requirements are intentionally open. We want to understand how you analyze ambiguity, define assumptions, split development work into tasks, use AI tools, and make technical decisions.

You may use AI tools such as ChatGPT, Claude, Cursor, Copilot, or similar.

---

## Running the Project

For setup and run instructions see **[SETUP.md](SETUP.md)**.

---

## Expected Duration

This challenge is designed to be completed in **3 to 4 hours**.

We do not expect a production-ready system. We expect a clear, functional MVP with good analysis, documented trade-offs, meaningful tests, and a reasonable implementation.

---

## Repository Notes

The repository already includes the base setup required to run with:

- Spring Boot
- PostgreSQL
- Basic application structure
- Database connectivity
- An existing endpoint that reads information from the database

You should build your solution on top of the existing project.

You do **not** need to add Kafka, SQS, Pub/Sub, Flyway, Liquibase, Docker, or any external event infrastructure.

---

# Goal

Build a service with two endpoints:

```
POST /events
GET /traces/{traceId}/status
```

The service must:

1. Receive events associated with a `traceId`.
2. Track the current state of the distributed flow.
3. Allow an event to define the next expected event and the TTL to wait for it.
4. Allow an event to indicate that the flow has finished.
5. Return the current status of the flow by `traceId`.
6. Detect TTL expiration when the expected next event does not arrive on time.

---

# Functional Requirements

## 1. Receive Events

The service must expose:

```
POST /events
```

This endpoint receives an event related to a distributed flow.

### Request Body Contract

```json
{
  "eventId": "evt-001",
  "traceId": "trace-123",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120,
  "finalEvent": false,
  "metadata": {
    "country": "MX",
    "entityId": "company-123"
  }
}
```

### Field Description

|         Field         |   Type   | Required |                            Description                             |
|-----------------------|----------|----------|--------------------------------------------------------------------|
| `eventId`             | string   | Yes      | Unique identifier of the event.                                    |
| `traceId`             | string   | Yes      | Identifier of the distributed flow.                                |
| `eventName`           | string   | Yes      | Name of the event being reported.                                  |
| `result`              | string   | Yes      | Result of the event. Allowed values: `SUCCESS`, `ERROR`.           |
| `occurredAt`          | datetime | Yes      | Date and time when the event occurred.                             |
| `nextExpectedEvent`   | string   | No       | Name of the next event expected for this trace.                    |
| `nextEventTtlSeconds` | number   | No       | Maximum number of seconds to wait for the next expected event.     |
| `finalEvent`          | boolean  | No       | Indicates whether this event completes the flow. Default: `false`. |
| `metadata`            | object   | No       | Flexible metadata associated with the event.                       |

---

## 2. Query Trace Status

The service must expose:

```
GET /traces/{traceId}/status
```

This endpoint returns the current state of the flow associated with the given `traceId`.

The status must be calculated based on the received events and the TTL of the next expected event.

The service does **not** need to implement a scheduler or background job. TTL expiration may be evaluated when the status endpoint is called.

---

# Trace Statuses

The service must support the following statuses:

|         Status          |                                               Description                                                |
|-------------------------|----------------------------------------------------------------------------------------------------------|
| `STARTED`               | The first event was received, but there is no next expected event defined and the flow is not completed. |
| `WAITING_OTHER_EVENT`   | The latest event defined a next expected event and its TTL has not expired yet.                          |
| `TTL_EXPIRED_FOR_EVENT` | The expected next event did not arrive before the configured TTL expired.                                |
| `COMPLETED`             | A received event marked the flow as completed using `finalEvent = true`.                                 |

---

# Status Response Contract

The exact response structure is part of the design you must define.

However, the response should include enough information to understand the current state of the trace, such as:

```json
{
  "traceId": "trace-123",
  "status": "WAITING_OTHER_EVENT",
  "lastEventName": "APPLICATION_RECEIVED",
  "lastEventResult": "SUCCESS",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextExpectedBefore": "2026-06-15T10:02:00Z",
  "eventsReceived": 1
}
```

You may add or remove fields if your design justifies it. Please document your decision.

---

# Expected Behavior

## First Event

When the first event for a `traceId` is received, the service must create the trace state.

The resulting status depends on the event:

- If the event defines a next expected event and TTL, the trace should move to `WAITING_OTHER_EVENT`.
- If the event does not define a next expected event and is not final, the trace should remain in `STARTED`.
- If the event is marked as final, the trace should move to `COMPLETED`.

---

## Waiting for Another Event

When an event defines `nextExpectedEvent` and `nextEventTtlSeconds`, the trace should wait for that event until the TTL expires.

You must decide and document how the TTL is calculated.

For example, you may calculate it from:

- `occurredAt`
- the time the service received the event
- another approach you consider better for this MVP

---

## Expected Event Arrives

If the next received event matches the expected event, the trace should advance.

The new event may:

- define another expected event;
- complete the flow;
- leave the flow in another valid state according to your design.

---

## TTL Expiration

If the expected event does not arrive within the configured TTL, the trace status must be reported as:

```
TTL_EXPIRED_FOR_EVENT
```

A real alerting system is not required. For this MVP, the expired status is enough to represent the alert.

---

## Final Event

If an event is received with `finalEvent = true`, the trace must be marked as:

```
COMPLETED
```

A completed trace should not be reported as expired.

---

## Event Result

The event result must support:

```
SUCCESS
ERROR
```

The `result` indicates the outcome of the event, not necessarily the overall status of the trace.

For example, a flow may be completed with a final event whose result is `ERROR`.

---

# Database Requirement

You must define the database schema required for your solution.

One of your development tasks must be:

> Define the DDL for the data model and include the initialization script inside the `docker/init-scripts/db/` folder.

You do **not** need to use Flyway, Liquibase, or any similar migration tool. A plain SQL initialization script is enough.

Your schema should support the behavior required by the challenge. You are expected to make and document your own decisions regarding:

- tables;
- columns;
- constraints;
- indexes;
- whether to store event history, current trace state, or both;
- how to store `metadata`.

---

# Open Questions

Some requirements are intentionally open. You are expected to identify them, make reasonable decisions, and document your assumptions.

Please include these decisions in your `README.md`.

Examples of open questions:

1. What should happen if the same `eventId` is received more than once?
2. What should happen if an event arrives with a different `eventName` than the currently expected event?
3. What should happen if the expected event arrives after the TTL already expired?
4. Should TTL be calculated from `occurredAt` or from the time the event was received by the service?
5. Should a completed trace accept more events?
6. What should happen if the first event is also a final event?
7. What should happen if an event with `result = ERROR` defines a next expected event?
8. Should `metadata` be stored as JSON, structured columns, or ignored?
9. How should the service avoid inconsistent trace states?
10. What should be returned when querying a `traceId` that does not exist?

There is no single correct answer for all of these. We care about your reasoning, trade-offs, and implementation quality.

---

# Required Deliverables

Your submitted fork must include:

1. Functional code.
2. Database schema DDL.
3. SQL initialization script inside the `docker/init-scripts/db/` folder.
4. `README.md` updated with:
   - problem understanding;
   - assumptions;
   - technical decisions;
   - trade-offs;
   - how to run the project;
   - how to run the Hurl tests;
   - request and response examples.
5. `TASKS.md` with the tasks used during development.
6. `AI_USAGE.md` with the AI tools and prompts used.
7. Unit tests.
8. Hurl end-to-end tests covering the expected use cases.
9. All Hurl tests must pass successfully.

---

Submission Instructions

# TASKS.md Requirement

The `TASKS.md` file is important.

We want to understand how you split the problem before implementing it, especially if you use an LLM to help you write the code.

A good task breakdown should avoid vague instructions such as:

```
Implement the whole challenge.
```

or:

```
Create the watchdog service.
```

Those tasks are too broad and may cause an LLM to infer too much, spend more time, produce unnecessary code, or use more tokens than needed.

Instead, prefer small and explicit tasks.

Example:

```markdown
# Tasks

## Task 1 — Define data model and DDL

- Define the tables required to support the solution.
- Define constraints and indexes.
- Add SQL initialization script under `docker/init-scripts/db/`.

## Task 2 — Implement event ingestion contract

- Create the request contract for `POST /events`.
- Validate required fields.
- Persist the received event.
- Create or update trace state.

## Task 3 — Implement trace status logic

- Implement the logic to return `STARTED`, `WAITING_OTHER_EVENT`, `TTL_EXPIRED_FOR_EVENT`, or `COMPLETED`.
- Define how TTL is calculated.
- Document edge-case decisions.

## Task 4 — Implement status endpoint

- Create `GET /traces/{traceId}/status`.
- Return the current trace state.
- Handle unknown `traceId`.

## Task 5 — Add tests

- Add unit tests for the core state transition logic.
- Add Hurl tests for at least two end-to-end scenarios.
```

You may define your own tasks. The important part is that they are clear, scoped, and useful for development.

---

# Unit Tests Requirement

You must include unit tests.

We do not expect unit tests to be randomly selected by an LLM. We expect you to define a clear testing standard and then use it consistently.

Your unit tests should focus on the core business logic, especially:

- first event creates the trace state;
- event with next expected event moves the trace to `WAITING_OTHER_EVENT`;
- TTL expiration returns `TTL_EXPIRED_FOR_EVENT`;
- final event moves the trace to `COMPLETED`;
- duplicate event behavior, if you choose to support it;
- late event behavior, if you choose to support it.

You do not need to test every possible edge case. We care more about whether your tests are meaningful, consistent, and aligned with your decisions.

---

## Unit Test Prompt Requirement

If you use AI to define or generate unit tests, you must include the prompt you used in `AI_USAGE.md`.

The prompt should define a testing standard. It should not simply ask the LLM to “write any tests”.

Avoid prompts like:

```
Write unit tests for this service.
```

Prefer prompts that define clear expectations, for example:

```
Define unit tests for the Event Watchdog state transition service.

Use the following standard:
- Test method names should follow: shouldExpectedBehavior_WhenCondition.
- Each test should validate one business rule only.
- Use Arrange / Act / Assert structure.
- Avoid testing framework or Spring wiring unless necessary.
- Focus on state transitions, TTL expiration, final event behavior, duplicate events, and late events.
- Do not add tests for behavior not defined in the challenge unless clearly marked as an assumption.
- For every test, explain which requirement or assumption it validates.
```

You may use your own standard. The important part is that your prompt makes the expected testing style explicit.

---

# E2E Validation with Hurl

The Hurl tests are part of the official validation criteria for this challenge.

We will use the Hurl end-to-end tests to validate the expected use cases implemented by the candidate. These tests are expected to run successfully in **100% of the covered scenarios**.

The goal of the Hurl tests is to validate the service from the outside, using the public HTTP contract, not internal implementation details.

The Hurl tests should validate behavior through the public HTTP API:

```
POST /events
GET /traces/{traceId}/status
```

Do not rely on direct database queries for Hurl validation unless you clearly justify it.

---

## Required Hurl Coverage

At minimum, the Hurl tests must cover:

1. A trace that starts and reaches `STARTED`.
2. A trace that moves to `WAITING_OTHER_EVENT`.
3. A trace that reaches `COMPLETED`.
4. A trace that reaches `TTL_EXPIRED_FOR_EVENT`.

If your implementation includes additional decisions, such as duplicate event handling, late event handling, or unexpected event handling, please include Hurl tests for those scenarios as well.

A suggested folder structure is:

```
hurl/
  started-flow.hurl
  waiting-other-event-flow.hurl
  completed-flow.hurl
  ttl-expired-flow.hurl
```

Please include instructions in the README explaining how to run the Hurl tests.

Example:

```bash
hurl --test hurl/*.hurl
```

---

# AI-Assisted Implementation

You may use AI tools freely to implement this challenge.

This includes, but is not limited to:

- data model design;
- DDL definition;
- Spring components;
- controllers;
- services;
- repositories;
- DTOs;
- unit tests;
- Hurl scripts;
- documentation;
- refactoring;
- debugging.

Using AI is allowed and expected.

However, the candidate is responsible for understanding the final solution.

During the technical interview, we may ask questions about any part of the implementation, including:

- why the data model was designed that way;
- why certain tables, columns, constraints, or indexes were created;
- why a specific state transition was implemented;
- how TTL expiration is calculated;
- how duplicate events are handled;
- how late events are handled;
- how unexpected events are handled;
- why certain unit tests were included or excluded;
- why the Hurl scenarios were selected;
- how the implementation would change with more time;
- what parts were generated by AI and what parts were manually adjusted.

The purpose is not to penalize AI usage. The purpose is to understand whether the candidate can reason about what the LLM produced and whether they can explain, validate, and challenge the generated code.

Generated code is acceptable. Unexplained generated code is not.

---

# AI_USAGE.md Requirement

Please include an `AI_USAGE.md` file with:

1. AI tools used.
2. Main prompts used.
3. Prompt used to define the unit test standard.
4. Prompts used to generate or refine Hurl tests.
5. What parts of the solution were generated or assisted by AI.
6. Which AI suggestions you accepted.
7. Which AI suggestions you rejected and why.
8. Any important correction you made to the AI output.
9. Any part of the generated code that required manual review or adjustment.

Example structure:

```markdown
# AI Usage

## Tools Used

- Claude
- ChatGPT
- Cursor

## Prompts

### Prompt 1 — Requirement analysis

> Help me identify edge cases for a service that receives distributed events and tracks TTL expiration for the next expected event.

### Prompt 2 — Task breakdown

> Split this challenge into small implementation tasks suitable for an LLM-assisted workflow. Avoid broad tasks that require too much inference.

### Prompt 3 — Unit test standard

> Define unit tests for the Event Watchdog state transition service.
>
> Use the following standard:
> - Test method names should follow: shouldExpectedBehavior_WhenCondition.
> - Each test should validate one business rule only.
> - Use Arrange / Act / Assert structure.
> - Focus on state transitions and TTL expiration.
> - Do not add tests for behavior not defined in the challenge unless clearly marked as an assumption.

### Prompt 4 — Hurl E2E scenarios

> Define Hurl end-to-end tests for the public HTTP contract of the Event Watchdog service.
>
> Cover these scenarios:
> - trace starts successfully;
> - trace waits for another event;
> - trace completes successfully;
> - trace expires when the expected event does not arrive within TTL.
>
> Validate only public API responses. Do not assert internal database details.

## Accepted Suggestions

- Example: Using lazy TTL evaluation in the status endpoint.
- Example: Storing event metadata as JSON.

## Rejected Suggestions

- Example: Kafka-based implementation, because the challenge does not require real event infrastructure.
- Example: Scheduler-based expiration, because lazy evaluation is enough for the MVP.

## Manual Decisions

- Example: TTL is calculated from `occurredAt`.
- Example: Duplicate `eventId` returns a conflict response.
- Example: A completed trace does not accept new events.
```

---

# Out of Scope

The following items are not required:

- Kafka, SQS, Pub/Sub, or any real message broker.
- Scheduler or background job.
- External alert notification system.
- UI.
- Authentication or authorization.
- Docker changes, unless you consider them necessary.
- Flyway, Liquibase, or database migration tools.
- Multi-tenant support.
- Multiple dynamic flow definitions.
- Production-grade observability.
- Distributed locks.
- Retry mechanisms.

---

# Submission Instructions

Please submit your solution as a fork of this repository.

## Expected Submission Format

1. Fork this repository.
2. Implement your solution in your fork.
3. Push all required changes to your fork.
4. Share the repository URL with the recruiting or interview team.

If your fork is private, please make sure the required reviewers have access before submitting it.

Do not submit the solution as a ZIP file unless explicitly requested by the team.

## Submission Checklist

Before submitting, please make sure your fork includes:

- Functional implementation.
- Database schema DDL.
- SQL initialization script inside the `docker/init-scripts/db/` folder.
- Updated `README.md`.
- `TASKS.md`.
- `AI_USAGE.md`.
- Unit tests.
- Hurl E2E tests.
- Instructions to run the application.
- Instructions to run the Hurl tests.
- All covered Hurl scenarios passing successfully.

The submitted repository should be self-contained enough for reviewers to run, inspect, and discuss during the technical interview.

# Evaluation Criteria

We will evaluate more than the final code.

Because this challenge is designed to be completed in **3 to 4 hours**, we do not expect every area to be equally polished. Candidates should prioritize the most important parts first.

## Highest-Weight Criteria

The following criteria carry the most weight:

| Priority |                    Criteria                    |                                                                       What we are looking for                                                                        |
|----------|------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1        | Requirement analysis and task breakdown        | Ability to identify ambiguity, define reasonable assumptions, and split the work into clear, scoped tasks that reduce unnecessary inference when using AI tools.     |
| 2        | Core implementation and technical design       | A simple but coherent implementation of events, trace state, TTL expiration, and completion using a reasonable data model.                                           |
| 3        | Validation and understanding of generated code | Hurl E2E tests passing for the expected use cases, meaningful unit tests, and ability to explain and defend implementation decisions during the technical interview. |

## Full Evaluation Criteria

|            Criteria             |                                       What we are looking for                                       |
|---------------------------------|-----------------------------------------------------------------------------------------------------|
| Requirement analysis            | Ability to identify ambiguity and define reasonable assumptions.                                    |
| Task breakdown                  | Clear, scoped tasks that reduce unnecessary inference when using AI tools.                          |
| Technical design                | Simple but coherent model for events, trace state, TTL, and completion.                             |
| Database design                 | Reasonable DDL, constraints, indexes, and initialization script.                                    |
| Implementation                  | Functional endpoints and correct core behavior.                                                     |
| Unit tests                      | Meaningful tests focused on business rules and state transitions.                                   |
| Hurl E2E tests                  | Public API validation for all expected use cases, with tests passing successfully.                  |
| AI usage                        | Clear documentation of prompts, accepted suggestions, rejected suggestions, and manual corrections. |
| Understanding of generated code | Ability to explain and defend implementation decisions during the technical interview.              |
| Communication                   | Clear README, trade-offs, and explanation of decisions.                                             |

A strong submission does not need to over-engineer the solution. A strong submission should show good judgment, a working core flow, clear validation, and ownership of the AI-assisted implementation.

---

# Interview Follow-up

After submitting the challenge, the technical interview may include questions about the implementation.

The interviewer may ask the candidate to explain:

- a specific class, function, or state transition;
- a DDL decision;
- a unit test;
- a Hurl scenario;
- a prompt used to generate part of the solution;
- a trade-off documented in the README;
- an edge case that was intentionally left out;
- how the implementation would evolve with more time.

The goal is to evaluate how the candidate works with AI-generated code, how they review it, how they reason about it, and whether they can take ownership of the final solution.

---

# Final Notes

Keep the solution simple.

We are not looking for a perfect event-driven platform. We are looking for a small and thoughtful implementation that shows how you reason about distributed events, TTL expiration, ambiguous requirements, database modeling, AI-assisted development, task decomposition, and testing standards.

--

# Problem Understanding

This challenge is about an event tracker with two endpoints: one that receives the events of a trace (`POST /events`) and one that reads the state of the trace (`GET /traces/{traceId}/status`). The challenge is intentionally simple, so it can be done in less than one day.

I tried to apply the standards I usually apply in my work:

- Specific response codes instead of broad ones, such as a `200` with an error in the body or a `400` for every error.
- Business logic isolated from the rest of the code (`TraceStateMachine`).
- Concrete classes whenever possible.
- Spring facilities, such as controlling the rollback with exceptions (`noRollbackFor`).

The main challenges were:

- Trusting that the Hurl tests are well implemented, since Hurl was new to me.
- Thinking ahead about all the parts, and going back to review some decisions or wrong understandings. For example, it was not clear what to do when a trace is in `WAITING_OTHER_EVENT` and something else happens.

# Data Model

The schema lives in `docker/init-scripts/db/01-init-schema.sql`, inside `clarops_challenge_schema`. The tables have no relationship between them.

```mermaid
erDiagram
    trace_state {
        varchar trace_id PK "VARCHAR(255)"
        varchar last_event_name "VARCHAR(255), NOT NULL"
        boolean success "NOT NULL, false when result = ERROR"
        timestamptz occurred_at "NOT NULL, occurredAt of the last event"
        char status "CHAR(1), NOT NULL, S W E or C"
        varchar next_expected_event "VARCHAR(255), required when next_expected_before is set"
        timestamptz next_expected_before "receivedAt + nextEventTtlSeconds"
        bigint events_received "NOT NULL, DEFAULT 0, >= 0"
    }
    health {
        bigserial id PK
        varchar message "VARCHAR(255), NOT NULL"
    }
```

Status codes: `S` = `STARTED`, `W` = `WAITING_OTHER_EVENT`, `E` = `TTL_EXPIRED_FOR_EVENT`, `C` = `COMPLETED`.

# API Examples

In the examples, the service receives each event one second after its `occurredAt`, and `nextExpectedBefore` is that receipt time plus `nextEventTtlSeconds` (answer 4).

## Event that waits for another event

`POST /events`

```json
{
  "eventId": "evt-001",
  "traceId": "trace-123",
  "eventName": "APPLICATION_RECEIVED",
  "result": "SUCCESS",
  "occurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextEventTtlSeconds": 120,
  "finalEvent": false,
  "metadata": {
    "country": "MX",
    "entityId": "company-123"
  }
}
```

Response `200 OK`, the same body returned by `GET /traces/trace-123/status` before the deadline:

```json
{
  "traceId": "trace-123",
  "status": "WAITING_OTHER_EVENT",
  "lastEventName": "APPLICATION_RECEIVED",
  "lastEventResult": "SUCCESS",
  "lastEventOccurredAt": "2026-06-15T10:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextExpectedBefore": "2026-06-15T10:02:01Z",
  "eventsReceived": 1
}
```

## Expected event that completes the flow

`POST /events` before the deadline:

```json
{
  "eventId": "evt-002",
  "traceId": "trace-123",
  "eventName": "RULES_EVALUATED",
  "result": "ERROR",
  "occurredAt": "2026-06-15T10:01:00Z",
  "finalEvent": true
}
```

Response `200 OK`:

```json
{
  "traceId": "trace-123",
  "status": "COMPLETED",
  "lastEventName": "RULES_EVALUATED",
  "lastEventResult": "ERROR",
  "lastEventOccurredAt": "2026-06-15T10:01:00Z",
  "nextExpectedEvent": null,
  "nextExpectedBefore": null,
  "eventsReceived": 2
}
```

## Event without a next expected event

`POST /events` with `"eventId": "evt-101"`, `"traceId": "trace-456"`, `"eventName": "APPLICATION_RECEIVED"`, `"result": "SUCCESS"`, `"occurredAt": "2026-06-15T11:00:00Z"` and no `nextExpectedEvent`. Response `200 OK`:

```json
{
  "traceId": "trace-456",
  "status": "STARTED",
  "lastEventName": "APPLICATION_RECEIVED",
  "lastEventResult": "SUCCESS",
  "lastEventOccurredAt": "2026-06-15T11:00:00Z",
  "nextExpectedEvent": null,
  "nextExpectedBefore": null,
  "eventsReceived": 1
}
```

## Expected event that did not arrive in time

`GET /traces/trace-789/status` after `nextExpectedBefore`, with no other event received. Response `200 OK`:

```json
{
  "traceId": "trace-789",
  "status": "TTL_EXPIRED_FOR_EVENT",
  "lastEventName": "APPLICATION_RECEIVED",
  "lastEventResult": "SUCCESS",
  "lastEventOccurredAt": "2026-06-15T12:00:00Z",
  "nextExpectedEvent": "RULES_EVALUATED",
  "nextExpectedBefore": "2026-06-15T12:02:01Z",
  "eventsReceived": 1
}
```

If `RULES_EVALUATED` arrives after the deadline, `POST /events` returns `409 Conflict`, and the status keeps `TTL_EXPIRED_FOR_EVENT` with `lastEventResult` set to `ERROR` (answers 3 and 15).

## Errors

|                                                                            Case                                                                            |        Response         |
|------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------|
| Event name different from `nextExpectedEvent` (answer 2)                                                                                                   | `409 Conflict`          |
| Any event after the deadline, or for an expired trace (answers 3, 14 and 15)                                                                               | `409 Conflict`          |
| Event for a `COMPLETED` trace (answer 5)                                                                                                                   | `409 Conflict`          |
| Event for a trace whose last event has result `ERROR` (answers 7 and 11)                                                                                   | `409 Conflict`          |
| Missing required field, `result` outside `SUCCESS` and `ERROR`, `occurredAt` without offset, text field over 255 characters, or `nextEventTtlSeconds` <= 0 | `400 Bad Request`       |
| Request body larger than 1MB (answer 13)                                                                                                                   | `413 Content Too Large` |
| `GET` for an unknown `traceId` (answer 10)                                                                                                                 | `404 Not Found`         |

Error bodies use the Spring Boot default format:

```json
{
  "timestamp": "2026-06-15T10:05:00.000+00:00",
  "status": 409,
  "error": "Conflict",
  "path": "/events"
}
```

# Running the Tests

The unit tests run in the local gate, together with Spotless:

```bash
./mvnw clean spotless:apply verify
```

The Hurl end-to-end tests need [Hurl](https://hurl.dev) installed and the application running on `localhost:8080`:

```bash
./mvnw spring-boot:run     # first terminal
hurl --test hurl/*.hurl    # second terminal
```

- `ttl-expired-flow.hurl`, `late-event-flow.hurl` and `late-unexpected-event-flow.hurl` wait 3 seconds, because the TTL counts from the time the service receives the event (answer 4) and Hurl can't change the service clock.
- The data stays in the database between runs, so the files build `eventId` and `traceId` with `{{newUuid}}` and can run again without recreating the database.
- The two fixtures in `hurl/fixtures/` have a fixed `traceId`. The body of `payload-too-large.json` is rejected before it reaches the database; the trace of `payload-at-limit.json` keeps the events of earlier runs, so `payload-at-limit.hurl` checks only the response code and the `traceId`.

# Decisions

## Use empty class instead of interface

Usually, I opt for interfaces when I have some kind of expectation to have more than a single implementation of the class. Since this project is meant to be simple, I don't see any gain in adding unnecessary complexity.

## Left the database password as CHANGE_ME

The password isn't changed to run the application since the values are only for local usage. In a real case the image would access the password through a key vault.

## The primary key is the only index

Both `POST /events` and `GET /traces/{traceId}/status` read a single row of `trace_state` by `trace_id`. The primary key index already makes this lookup cheap, so no other index is needed.

## We limited the size of the event to 1MB. Bigger events will receive an error.

This challenge didn't define the limits, so I defined a reasonable value. The Datadog limit is 1MB (https://docs.datadoghq.com/logs/log_collection/?tab=host).

The limit is 2^20 bytes and applies to `POST /events`. A request without `Content-Length` (chunked) is read up to one byte past the limit, so it is also rejected with `413 Content Too Large` before the JSON is parsed.

## Only the current state of each trace is stored

This API doesn't need to provide historical data, so we don't save every received event. Each trace has a single row with its most recent information, which is enough to answer `GET /traces/{traceId}/status` and to validate the next event.
Also, we won't store any information that is not needed for this endpoint.

## The status response returns `lastEventOccurredAt`

The status response adds `lastEventOccurredAt`, the `occurredAt` of the last event received. It lets the user see how long the trace has been waiting since the last event happened.

## The status is stored as a single character instead of an auxiliary table

The trace status is a `CHAR(1)` column (`S` = `STARTED`, `W` = `WAITING_OTHER_EVENT`, `E` = `TTL_EXPIRED_FOR_EVENT`, `C` = `COMPLETED`), restricted to these four values by a `CHECK` constraint and mapped to an enum in Java. We didn't opt for an auxiliary status table to avoid an unnecessary join on each request.

## Data consistency is enforced by database constraints

We opted for constraints in the database (`NOT NULL`, `CHECK` on the status, on `events_received`, and on the expected event when there is a deadline) to guarantee the data consistency and to keep anyone from updating a value wrongly, even outside the application.

## The late-event update is committed before the 409 is returned

When the expected event arrives after the TTL (answer 3), the trace must stay updated to `TTL_EXPIRED_FOR_EVENT` with result `ERROR` even though the request is rejected. Spring rolls back a transaction when a `RuntimeException` leaves a `@Transactional` method, so the service throws a custom exception for this rejection and declares it in `noRollbackFor`. The transaction commits the update, and the exception is mapped to 409 - Conflict.

## Endpoints are served without the `/api` prefix

The challenge contract defines `POST /events` and `GET /traces/{traceId}/status`, so the `/api` context path was removed. The existing health endpoint keeps its documented path, `/api/health`.

## `POST /events` returns 200 with the trace status

When an event is accepted, `POST /events` returns `200 OK` with the same body as `GET /traces/{traceId}/status`, showing the trace state after the event.

HTTP recommends `201 Created` with a `Location` header when a `POST` creates a resource ([RFC 9110, section 9.3.3](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.3.3)), but this is a guide (`SHOULD`), not a rule. Returning the trace lets the client see what was persisted, such as the deadline the service calculated from the time it received the event (`nextExpectedBefore`).

## Columns of `trace_state`

- `next_expected_before` stores the deadline (time the event was received plus `nextEventTtlSeconds`) instead of the receipt time and the TTL. The expiration check becomes a single comparison with the current time.
- There is no `received_at`: the receipt time is only used to calculate `next_expected_before`.
- There is no `final_event`: it would repeat `status = COMPLETED`, and two columns with the same fact could disagree.
- `success` is a boolean, because `result` accepts only `SUCCESS` and `ERROR`. It has no default, because `result` is required.
- `occurred_at` keeps the `occurredAt` of the last event, returned as `lastEventOccurredAt`.
- There is no `last_event_id`: repeated `eventId` values are accepted as normal events (answer 1).
- `events_received` is a counter of the accepted events, because the events themselves are not stored.
- `metadata` is not stored (answer 8).

## A final event ignores the next expected event

An event with `finalEvent = true` that also sends `nextExpectedEvent` or `nextEventTtlSeconds` is accepted. The trace is marked as `COMPLETED`, as the challenge requires for any final event, and the next expected event and its deadline are dropped, so the trace doesn't look like it is still waiting for something.

## Concurrent scenarios are not tested with Spring integration tests

For the sake of simplicity, we won't use Spring integration tests to test concurrent scenarios: the `SELECT ... FOR UPDATE` lock (answer 9) and two first events of the same trace arriving at the same time. These scenarios have no automated test, because Hurl runs the requests of a file one after the other and can't make requests of the same trace overlap.

## `nextEventTtlSeconds` must be positive

A request with `nextEventTtlSeconds` equal to zero or negative gets `400 Bad Request`. The TTL counts from the time the event is received and is exclusive (answers 4 and 14), so a TTL of zero would create a trace that is already expired, and a negative one a deadline in the past.

## `WAITING_OTHER_EVENT` also covers a trace with no expected event

This is an ambiguity of the challenge document: it defines `STARTED` only for the first event ("The first event was received, but there is no next expected event defined and the flow is not completed") and doesn't say which status a later event leads to when it has no `nextExpectedEvent` and is not final. We decided that `WAITING_OTHER_EVENT` also covers this case, with `nextExpectedEvent` null: the trace waits for any other event, has no deadline and never expires.

## Text fields are limited to 255 characters

`traceId`, `eventName` and `nextExpectedEvent` accept at most 255 characters, the size of their `VARCHAR(255)` columns. A longer value gets `400 Bad Request` instead of a database error. The reason behind it is to limit the payload size (it works well with the limit on the payload size).

## `occurredAt` must have a time zone offset

An `occurredAt` without an offset, such as `2026-06-15T10:00:00`, gets `400 Bad Request`. Without the offset the instant is ambiguous, and the service stores dates in UTC (answer 12).

## A TTL without a next expected event is accepted

An event with `nextEventTtlSeconds` and no `nextExpectedEvent` is valid. With no expected event there is nothing to wait for, so the TTL is ignored: `nextExpectedBefore` stays null, and the status follows answer 11 (`STARTED` for the first event, `WAITING_OTHER_EVENT` for a later one). The database also requires an expected event when there is a deadline (`trace_state_deadline_needs_event_check`).

## An expired trace rejects every event with 409

After the deadline, any event for the trace gets `409 Conflict`, whether it is the expected event or not, so answer 2 applies only before the deadline. The first of these events records the expiration: status `TTL_EXPIRED_FOR_EVENT` and result `ERROR` (answers 3 and 15). Every later event for the expired trace also gets `409 Conflict`, and the trace doesn't change.

## Dates are returned in UTC

The service stores the dates in UTC (answer 12) and returns them in UTC: an `occurredAt` of `2026-06-15T07:00:00-03:00` is returned as the `lastEventOccurredAt` `2026-06-15T10:00:00Z`.

The dates in the response are truncated to seconds, as in the examples of this document: a deadline of `2026-06-15T10:02:01.834351Z` is returned as `2026-06-15T10:02:01Z`. The truncation happens only when the response is written; the stored dates keep their full precision.

## A trace with an `ERROR` result accepts no more events, but still expires

An event with result `ERROR` that is not final leaves the trace in an inconsistent state, with or without a next expected event, so further events get `409 Conflict` and are not counted (answers 7 and 11). A trace that waits for an event with a deadline still expires: after the deadline, its status is `TTL_EXPIRED_FOR_EVENT`, like any other waiting trace.

## Concurrent events of a trace use a pessimistic lock

Answer 9 uses a pessimistic lock (`SELECT ... FOR UPDATE`) instead of optimistic locking with a version column, because we expect more writes than reads. Every event updates the row of its trace: with optimistic locking, one of two concurrent events of the same trace would fail and need a retry; with the pessimistic lock, the second event waits for the first one.

## Two first events of the same trace are handled with `ON CONFLICT DO NOTHING`

The challenge doesn't say what happens when two first events of the same trace arrive at the same time. When the service creates a trace, it uses `ON CONFLICT DO NOTHING`, so only one of the two events creates it and becomes the first event. The other one waits and is then handled as the next event of the trace, with the same rules as any later event, so it may be rejected with `409 Conflict`. No automated test covers this due the fact that we area avoiding tests when elements run in parallel for sake of simplicity.

## The implementation is divided into three parts

The implementation (Task 5 in `TASKS.md`) is divided into three parts to make it easier to validate the outcome of each one, and each part is checked only by the tests of its functionality: `TraceStateMachine`, checked by `TraceStateMachineTest`; `POST /events`, checked by `EventRequestTest` and the Hurl files that don't use the status endpoint (`invalid-request.hurl`, `repeated-event-flow.hurl` and `payload-at-limit.hurl`); and `GET /traces/{traceId}/status` with the 1MB limit, checked by `./mvnw verify` and the whole Hurl suite.

# Trade-offs

A summary of the trade-offs recorded in the decisions and answers above.

- Only the current state of each trace is stored, with no event history. One row per trace is enough for the status endpoint, but a repeated `eventId` can't be detected and is accepted as a normal event (answer 1), and `metadata` is not stored (answer 8).
- The TTL counts from the time the service receives the event. There is no need to synchronize the clocks of different services, and the deadline depends on when the event reaches the service (answer 4).
- A completed trace rejects new events with 409, so the service doesn't need to handle events out of order (answer 5).
- An event with result `ERROR` leaves the trace inconsistent, and the trace accepts no more events (answers 7 and 11).
- The trace row is locked with `SELECT ... FOR UPDATE` instead of optimistic locking, because more writes than reads are expected, so concurrent requests for the same trace run one at a time (answer 9), and two first events of the same trace are handled with `ON CONFLICT DO NOTHING`. For the sake of simplicity, these concurrent scenarios have no automated test.
- The status is a `CHAR(1)` column with a `CHECK` constraint instead of an auxiliary table. Each request avoids a join, and the meaning of the codes lives in the DDL and in the Java enum.
- Services are concrete classes, with no interfaces. There is a single implementation of each one, so an interface would add complexity with no gain.
- Events larger than 1MB are rejected with 413 and not counted (answer 13), and the text fields accept at most 255 characters, which also limits the payload size.
- The dates in the response are truncated to seconds, as in the examples, while the service keeps their full precision.
- The database password stays as `CHANGE_ME` in the configuration, because the values are only for local use. A real deployment would read it from a key vault.

# Answers

1. What should happen if the same `eventId` is received more than once?
   Since we are only storing the status and not the whole set of events, then we can't easily know if an `eventId` was already sent, so we will accept it as a normal event.

2. What should happen if an event arrives with a different `eventName` than the currently expected event?
   409 - Conflict.

3. What should happen if the expected event arrives after the TTL already expired?
   409 - Conflict. After the 409, the trace status is updated to `TTL_EXPIRED_FOR_EVENT` and the last event result to `ERROR`.

4. Should TTL be calculated from `occurredAt` or from the time the event was received by the service?
   The TTL should be calculated from the moment that the event is received by this service. To use `occurredAt` to calculate we would need to synchronize the clocks from different systems. This is a complicated task and, sometimes, even impossible.

5. Should a completed trace accept more events?
   No. It should receive a 409. If we allow a completed trace to accept more events, then we would need to allow out of order events. Allowing out of order would increase the complexity of our system and could affect answer 2.

6. What should happen if the first event is also a final event?
   The spec in readme.md says "If the event is marked as final, the trace should move to `COMPLETED`." So we will handle it as a final event moving the state to final and not receiving any more events.

7. What should happen if an event with `result = ERROR` defines a next expected event?
   The status remains "status": "WAITING_OTHER_EVENT", but the "lastEventResult": "ERROR". Further events sent to this endpoint should return 409 and not increase `eventsReceived`, since we are already in an inconsistent state.

8. Should `metadata` be stored as JSON, structured columns, or ignored?
   Since our focus is to only answer the API of status then we will ignore the `metadata`. However, if we stored all the data, we would store it as plain JSON, as long as we didn't need to filter on it.

9. How should the service avoid inconsistent trace states?
   The consistent state is defined by the most recent event, kept in a table with one row per trace holding its most recent information. Before applying an event, the service reads the trace row with `SELECT ... FOR UPDATE` inside the transaction that updates it, checks whether the new event keeps the trace in a consistent state, and then updates the row.
   The lock makes concurrent requests for the same trace run one at a time, so two requests never decide based on the same state.

10. What should be returned when querying a `traceId` that does not exist?
    Should return 404 - Not Found following REST semi-standard.

11. What to do if an event doesn't have ttl or `nextExpectedEvent`?
    In case of missing `nextEventTtlSeconds` then `nextExpectedBefore` is null and the ttl is infinity.
    In case of missing `nextExpectedEvent` then `nextExpectedEvent` is null and any event is accepted, as long as the trace is in a consistent state: after an event with result `ERROR`, further events get 409 (answer 7).

12. What to do if an event happens during a daylight saving time change?
    Persist the data with UTC and only add timezone when needed to avoid those situations.

13. What to do if the event is bigger than 1MB?
    We will return a status error 413 and not count the event in `eventsReceived`.

14. What will happen if an event is received at the same instant that ttl is expired?
    The ttl is exclusive, meaning that the event won't be accepted and the state is an error

15. Are rejected events saved?
    No and `eventsReceived` counts only valid events, however, if an event comes after the ttl, it will update the status to `TTL_EXPIRED_FOR_EVENT` and result to `ERROR`.

