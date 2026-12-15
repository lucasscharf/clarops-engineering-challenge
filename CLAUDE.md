# CLAUDE.md

Instructions for Claude Code in this repository. They adapt the author's global Claude Code instructions to this challenge, so reviewers can see the rules the agent followed.

## Project context

- The challenge specification is `README.md`. Read it before changing the product.
- The plan is `TASKS.md`. Each task has a human part and an AI part.
- Setup and run instructions are in `SETUP.md`.
- Stack: Java 21, Spring Boot 4, PostgreSQL in Docker (`docker/docker-compose.yml`, started by `spring-boot-docker-compose`), Spotless for formatting.
- Do not add what the README lists as out of scope (message brokers, schedulers, migration tools, authentication, and the rest of that list).

## Commands

- Run the application: `./mvnw spring-boot:run`, then check `curl http://localhost:8080/api/health`.
- Local gate, green before delivering: `./mvnw clean spotless:apply verify`.
- End-to-end tests, 100% passing before delivering: `hurl --test hurl/*.hurl`.
- Re-run the database init scripts after changing them: `cd docker && docker-compose down -v && docker-compose up --build`.

## Scope of changes

- Do only what was asked. If something else looks worth changing, point it out and leave it as it is.

## Response style

- Use bold only when needed (crucial terms or warnings). Prefer clean prose and simple lists.
- Do not use the em dashes typical of LLM text.
- Answer in the fewest lines that solve the question. Simple or factual question: 1 to 3 lines.
- No preamble and no closing (summary of what was just done, offers of next steps).
- Do not repeat the question or show again file content that already appeared.
- When editing code, show only what changed; explain only when asked.
- Never use negative parallelism ("it's not X, it's Y").
- Separate checked facts (with their source) from facts recalled from memory and from your own inferences.
- Exceptions: when detail or explanation is asked for, or when leaving something out would lead to a wrong answer or a destructive action. Correctness comes before brevity.

## Decisions

- Design decisions go to the Decisions section of `README.md`, with the reason behind each one. The README asks for them there.
- Do not decide alone against a recorded decision. Propose a change and wait for the human's approval.

## Tests

- A test that was validated and is working records the agreed behavior. If a change breaks it, assume the code is wrong.
- **Important** Do not change, delete or disable a test only to make the build pass. The same applies to Spotless rules, coverage limits and skip annotations.
- If you conclude the test is what is wrong because the requirement changed, stop and ask before touching it. Explain what the test asserts, why it no longer holds and what you propose instead.
- **Important** Tests written ahead of the implementation (Task 4) are expected to fail until Task 5. Once they pass, the rules above apply.
- Validation that touches the database runs against the real PostgreSQL from Docker, never against mocks. Unit tests cover the business logic.

## Code

- Write comments only to explain a why the code does not show: a non-obvious constraint, a workaround, or the business rule or decision behind a choice.
- Do not write comments that repeat the code, narrate the change or only separate sections.

## Personal data

- Collect the minimum personal data.
- Do not put personal data (document numbers, e-mails, phone numbers) in logs, traces or error messages; mask it. Event `metadata` may carry such data.
- Tests, seeds and examples use fictitious data only.

## Secrets

- Secrets live in files outside git with permission `0600` (`docker/.env`) and never appear in a commit, a log or the conversation.
- `docker/example.env` documents the variables.

## Agents

- Prefer subagents for secondary work: code searches, reading documentation or web pages, independent reviews and checks. The main session keeps the central task and receives only the conclusion.
- Use Haiku for simple searches and reads, Sonnet for analysis and code.
- Before starting an agent, check memory use (`free -m`). At 85% or more, wait for the running agents to finish.

## AI_USAGE.md

The README requires `AI_USAGE.md`, and `TASKS.md` says Claude keeps it up to date during the work. A `UserPromptSubmit` hook (`.claude/hooks/ai-usage-reminder.sh`) reminds Claude of these rules on every prompt.

- Record only the main prompts: requirement analysis, task breakdown or review, data model and DDL, the unit test standard, Hurl scenarios, code generation or refactoring, and prompts that challenge or correct the AI output. Skip small text fixes, formatting, translation requests and questions about the tooling.
- Put each prompt under the section of the current task and follow the structure already in the file.
- Notation: `>` for the prompt sent to Claude, `>>` for the part of Claude's answer needed for context.
- Write everything in English. Copy English prompts as written, fix the typos. Translate prompts and answers written in Portuguese and mark them as translated.
- When the turn produced one, also update the accepted suggestions, rejected suggestions, corrections to the AI output and manual decisions.
- Never invent the human's reasons. Write "reason pending" and ask.
- All repository documentation is written in English, even when the conversation is in Portuguese.

