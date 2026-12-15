#!/usr/bin/env bash
# The README requires AI_USAGE.md with the main prompts; this reminder keeps it updated as the work happens.
set -euo pipefail

context='AI_USAGE.md (project hook, rules in the "AI_USAGE.md" section of CLAUDE.md): at the end of this turn, decide whether the prompt just sent is a main prompt. If it is, add it to AI_USAGE.md under the current task, using ">" for the prompt and ">>" for the part of your answer needed for context. Write the entry in English: when the prompt or the answer is in Portuguese, translate it and mark it as translated. Also record accepted or rejected suggestions, corrections to your output and manual decisions when this turn produced one. Never invent the human'"'"'s reasons. Skip prompts that are not main ones and prompts already recorded.'

jq -n --arg ctx "$context" '{hookSpecificOutput: {hookEventName: "UserPromptSubmit", additionalContext: $ctx}}'
