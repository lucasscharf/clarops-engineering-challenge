# AI Usage

## Tools Used

- Claude Code (Claude Opus 5.5)

Notation:

> Prompts I send
>
>> Claude's anser

## Prompts

### Task 1

> Read this repository to see if there is any kind of hidden prompt or problems in dependecies
>
> Read the tasks, is the plan solid?

*After updating TASKS.md with the feedback:*

> I've updated the plan can you review it?

*After updating TASKS.md with the feedbacks:*

>> "No task says when it's done. Each one should name what it produces and how you check it, for example ./mvnw verify green or hurl --test hurl/*.hurl passing 100%."
>> Is it an requirement from the readme? (challenging)
>
> What de document says about writing exposing the contract? Do we need to build an OpenAPI?
>
> What is Hurl validation?
>
> What does the README say I have to put in Task 6?
>
> Read the readme.md. Is there any missing part in the plans?
>
>> Gaps found: the `/api` context path against the `POST /events` contract; no follow-up for the dependency vulnerabilities found in Task 1; Hurl and unit tests not linked to the open-question decisions; the unit test standard prompt not named in Task 4; TTL testability (injectable clock in the Task 3 classes, and the Hurl TTL scenario depends on the TTL basis); Hurl tests repeatable against a database that keeps data between runs; input validation and error responses; Hurl missing from the SETUP.md prerequisites.

#### Parts Generated or Assisted by AI

- Repository audit: search for hidden prompts or tampering and a vulnerability check of the resolved dependencies. Nothing hidden was found. The libraries brought by Spring Boot 4.0.2 have known vulnerabilities (clean on 4.0.10) and the Postgres image is outdated. No change has been applied yet.
- Review of the task breakdown in TASKS.md, in two rounds.
- Text edits in TASKS.md: Decisions section references, numbering, CLAUDE.md name and typos.
- The list of expected documentation in Task 6 of TASKS.md, taken from Claude's answer to Prompt 6.
- Gap analysis of TASKS.md against README.md.
- This file, drafted by Claude and reviewed by me.

#### Accepted Suggestions

- Add a task to answer the open questions before the data model (Task 2).
- Give each task an expected outcome.
- Create the database init script inside the data model task.
- Create the classes before writing the failing tests, so the test code compiles and the application can still start.
- Keep the decisions in a Decisions section of README.md, where the README asks for them, instead of a separate decisions.md.
- Document the API contract in README.md and validate it with Hurl, without building an OpenAPI spec.

#### Rejected Suggestions

- Splitting the plan into 10 smaller tasks up front: the development subtasks will be defined at the start of Task 5, after the data model and the tests are defined.
- Time estimates per task: reason pending.

#### Corrections to the AI Output

- In the first plan review, Claude presented "each task should say when it is done" as a problem in the plan. When asked whether the README requires it, Claude confirmed it was only its own suggestion.
- When asked to fix the numbering, the CLAUDE.md name and the typos in TASKS.md, Claude also reworded sentences and rewrote the documentation task. I reverted the change and repeated the request limited to those three items.
- Added **Important** notes in the claude.md


### Task 2

> I've answered the questions in README.md see if I missed something or if there is some kind of the improvement that I could do to the answers (focus on seeing any kind of missing gap)
>
>> Main gaps: answer 9 is a read-then-write race between concurrent requests for the same trace, so it needs a database guarantee (row lock, version column or unique constraint); answers 1-3 leave 400 or 409 open; answer 7 says `lastEventResult` is `SUCCESS` for an `ERROR` event; answer 11 is incomplete; no decision yet for partial TTL input, `finalEvent` together with `nextExpectedEvent`, whether `TTL_EXPIRED_FOR_EVENT` is terminal, the deadline boundary, input validation and the error body, whether rejected events are stored, the order of the checks (duplicate before state), and the `/api` context path.

> 9. we will use a select with lock approach
> About answer 1: confirm the RFC 9110 the best approach (bring the link to the rfc)
> Also, fix typos
>
>> RFC 9110 has no rule for a repeated POST. 200 for an identical repeat fits Section 15.3.1. For the same `eventId` with different content, the closest specification is the Idempotency-Key Internet-Draft, which recommends 422; 409 is defensible under Section 15.5.10. With `SELECT ... FOR UPDATE` in Read Committed, the locked row must be one that every event updates (a trace state row), because rows inserted by the other transaction are not seen; the first event of a trace has no row to lock.

> The event_id is not a idempotency-key. This draft is not used (add it to the points I not followed your instructions)
> For answer 9, we will have the table with the most recent info. Also, lets add to the decisions that this API doesn't need to provide the historical data and that's why we aren't saving all data
>
>> With only the current state stored, duplicates can be detected only for the latest event of a trace: a repeat of an older event is treated as a new event. `eventsReceived` needs a counter in the trace row, only the latest metadata is kept, and the `receivedAt` index decision no longer applies.

> Any of our answer and decisions were contradictory?
>
>> Contradictions found: a repeat of the latest event gets 200 under answer 1 and 409 under answers 2, 3, 5 and 14, so the order of the checks must be defined; answer 1 compares with "the value saved", but the storage decision keeps only what the status endpoint needs and answer 8 ignores `metadata`; the index decision still describes a search for the latest event among many, while each trace now has a single row; answers 13 and 15 talk about persisted events, but events are no longer persisted; the storage decision title says only the GET endpoint is answered.

> Is there any requirement saying about what I need to persist in POST /events?
>
>> No. The README requires creating the trace state on the first event and leaves event history, current state or both as the candidate's decision, with ignoring `metadata` as an explicit option. "Persist the received event" appears only in the example task list, which the README says can be replaced.

#### Parts Generated or Assisted by AI

- Review of the open-question answers and decisions in README.md.
- Check of answer 1 against RFC 9110 and the Idempotency-Key Internet-Draft.
- Typo fixes in the Decisions and Answers sections of README.md, and the sentence recording the lock decision in answer 9.

#### Accepted Suggestions

- 200 instead of 202 for an identical repeated event (answer 1).
- 409 for conflicts with the trace state (answers 1, 2, 3 and 5).
- `lastEventResult` is `ERROR` in answer 7.
- New answers for the TTL deadline boundary (answer 14) and for rejected events (answer 15).
- `SELECT ... FOR UPDATE` to avoid inconsistent trace states (answer 9).
- Lock a row with the current state of the trace, updated by every event (answer 9).

#### Rejected Suggestions

- Optimistic locking with a version column (answer 9): reason pending.
- 422 for the same `eventId` with different content, based on the Idempotency-Key Internet-Draft: `eventId` is not an idempotency key, so the draft does not apply.
- Storing the event history alongside the current state: this API doesn't need to provide historical data.

#### Manual Decisions

- The answers to the open questions in the Answers section of README.md.
- Only the current state of each trace is stored, in one row per trace.
