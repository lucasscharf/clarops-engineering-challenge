# Tasks

During the process, the AI_USAGE will be updated by Claude itself as part of its harness. The AI_USAGE will also contain any part I changed by hand in Claude's changes.
Each commit represents a single step or substep so it is possible to see the evolution of deliveries.

## Task 1 — Pre working tasks (ok)

Understand the codebase and the requirements to create the tasks (ok)
Follow the scripts to build and run the application (ok)
Create and review the tasks (ok)
Define any needed harness (CLAUDE.md, etc) (ok)
Guarantee that the /api/health works (ok)

Human part: execute the code, update anything that is necessary and run the code
AI part: verify if there is any security related problem in this codebase, review the tasks generated
Expected outcome: TASKS.md filled, CLAUDE.md filled (alongside any needed harness), have application running

## Task 2 - Answer open questions

There are some questions that need to be answered in the README.md, need to answer them (ok)
In this step other questions that arise should be answered (ok)

Human part: Define the approach to answer the questions
AI part: challenge the human about the answer
Expected outcome: the Decisions section in README.md filled with the answers

## Task 3 - Define the data model

Both API data model and database model (ok)
Define the DDL for the data model and include the initialization script inside the `docker/init-scripts/db/` folder. (ok)
Generate the empty classes for testing (ok)

Human part: define the data model, review the AI work
AI part: confirm if the requirements would be met by the solution, generate the init script
Expected outcome: An ER document with database schema in readme.md, examples of the output in readme.md, initialization script, update the Decisions section in README.md with the generated data model and reasons behind it

## Task 4 - Generate test (unit and hurl tests)

Understand about hurl testing and technology
Generate test definition
Validate the tests
Generate tests

Human part: Define what needs to be tested, review the generated test
AI part: confirm if the requirements would be fixed by the solution
Expected outcome: updating the Decisions section in README.md about the testing, all the prompts generated for the tests and a summary about the conversation, a set of tests written in junit and hurl (all failing)

## Task 5 - Create the code to pass into the tests

Create subtasks for development (I will delay until this task to define how we will do the development then I will update TASKS.md)
Generate code
Guarantee that the requirements were filled

AI part: generate the code
Human part: review the code generated, re-write any needed part
Expected outcome: a broken down plan with sub-tasks that will be used in this application, the code passing in all tests, any needed decision updated in the Decisions section in README.md

### Task 5.1 - Implement TraceStateMachine

Implement `start`, `apply` and `statusAt` following the answers and decisions in README.md
No Spring and no database in this step

Expected outcome: `./mvnw test -Dtest=TraceStateMachineTest` with the 32 unit tests passing

### Task 5.2 - Create the POST /events endpoint

Validate the request: `nextEventTtlSeconds` positive, text fields up to 255 characters, `finalEvent` optional with default `false`
Read the trace row with `SELECT ... FOR UPDATE`
Handle two first events of the same trace arriving at the same time (there is no row to lock yet), and check it by hand with parallel requests (no test covers it)
Commit the `TTL_EXPIRED_FOR_EVENT` update before returning the 409 (`noRollbackFor`)
Map the trace state to the response and return 200
Return 400 for invalid requests

Expected outcome: `EventRequestTest`, `hurl/invalid-request.hurl`, `hurl/repeated-event-flow.hurl` and `hurl/payload-at-limit.hurl` passing

### Task 5.3 - Create the GET /traces/{traceId}/status endpoint and the 1MB limit

Read the trace and calculate its status with `statusAt` and the current time
Return 404 for an unknown `traceId`
Reject request bodies larger than 1MB with 413, including requests without `Content-Length`

Expected outcome: `./mvnw clean spotless:apply verify` green and `hurl --test hurl/*.hurl` passing 100%

## Task 6 - Create the documentation < We are here

Update the readme
Add any needed
- problem understanding;
- assumptions;
- technical decisions;
- trade-offs;
- how to run the project;
- how to run the Hurl tests (repeated at README.md:463);
- request and response examples.

It also asks you to document these specific decisions:
- the fields of the status response (README.md:159);
- how the TTL is calculated (README.md:181);
- tables, columns, constraints, indexes, event history vs. current state, and how metadata is stored (README.md:252);
- the answers to the open questions, in the README itself (README.md:265-267).

In AI_USAGE.md (README.md:302 and README.md:519-530):
- AI tools used;
- main prompts used;
- the prompt that defines the unit test standard;
- the prompts used to generate or refine the Hurl tests;
- what was generated or assisted by AI;
- accepted suggestions;
- rejected suggestions, and why;
- important corrections made to the AI output;
- generated code that required manual review or adjustment.

AI part: generate the documentation according to the guide
Human part: review and increment generated documentation
Expected outcome: any missed documentation and important considerations

## Task 7 - Review checklist

The last step: review this project using the checklist, submit the code, add needed people in the repository and inform them

AI part: review the checklist
Human part: review the checklist
Expected outcome: everything working well with checklist filled
