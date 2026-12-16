---
name: setup-best-practices
description: Use once after the stack is locked (ADR-0001) and before feature code. Researches current best practices for each stack element and generates enforced per-stack rule files plus runnable lint/type/test config, each drafted and approved before finalizing.
---

# Setup Best Practices

Research the chosen stack to the current industry standard and turn it into enforced rules + tooling, so every
later slice is held to a professional bar by any model. Run once, after ADR-0001, before feature code. Create a
todo per stack element.

## 0. Read the stack

Open `docs/decisions/adr/0001-technology-stack.md`. List each element to standardise (language, framework,
database, frontend, test runner, anything else chosen).

## For each element — a gated loop

### 1. Research
Research current best practices + recommended tooling using the available tool ladder in
[references/research-howto.md](references/research-howto.md). State which tool you used. Write findings to a
dated note `docs/research/<element>-practices.md`. Never fabricate.

### 2. Draft the rule file
Draft `.claude/rules/<stack>-standards.md` (one per stack element, e.g. `python-standards.md`) following
[references/rule-file-recipe.md](references/rule-file-recipe.md): inherit the four non-negotiable directive
groups (comments / size / reuse / structure) in this element's form, then add its layer rules as ID-tagged
`MUST`/`MUST NOT` directives. ≤ ~120 lines, no prose, no tutorial code.

### 3. Gate: show + approve
Show the draft to the human and WAIT for approval before finalizing — a bad rule governs all future code, so
catch it now. Apply their edits.

### 4. Write + config
On approval, write the rule file, then generate the tooling config it references (e.g. `pyproject.toml`
ruff+mypy, `eslint`/`vitest`/`tsconfig`) so lint/type/test run immediately. Config values come from the
research, not memory.

## After all elements

- Add each new rule file to the `.claude/rules/README.md` index table.
- Fill the Build/test/lint section of the root `AGENTS.md` with the exact commands (via `sync-living-docs`).
- Confirm `opencode.jsonc`'s `.claude/rules/*.md` glob picks up the new files.

Done when every stack element has an approved `<stack>-standards.md` + runnable tooling, and the commands work.
