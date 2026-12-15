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

