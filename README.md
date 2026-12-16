<div align="center">

<img src=".github/assets/banner.png" alt="Spec-Driven Template: make AI coding agents build spec-first, one verified slice at a time" width="100%">

# Spec-Driven Development Template

**Clone-and-go template that makes AI coding agents build your project spec-first** — it interviews you,
researches a stack, lays down enforced guardrails, scaffolds to fit, then runs a
disciplined per-slice build loop. Tested with **Claude Code**, **Codex**, and **OpenCode**; built on the open
[AGENTS.md](https://agents.md) and [Agent Skills](https://agentskills.io) formats, so it should work in [other tools that read them](#tool-support).

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)](./LICENSE)
[![Use this template](https://img.shields.io/badge/Use%20this%20template-2ea44f?style=flat-square&logo=github)](https://github.com/asad-haider/spec-driven-template/generate)
[![GitHub stars](https://img.shields.io/github/stars/asad-haider/spec-driven-template?style=flat-square)](https://github.com/asad-haider/spec-driven-template/stargazers)
[![Last commit](https://img.shields.io/github/last-commit/asad-haider/spec-driven-template?style=flat-square)](https://github.com/asad-haider/spec-driven-template/commits)

[Quick start](#quick-start) · [How it works](./docs/TEMPLATE_GUIDE.md) · [Doc map](./docs/README.md) · [Contributing](./.github/CONTRIBUTING.md)

</div>

---

## What it is

Spec-driven development means the **spec is the source of truth** and code is produced from it — not the
reverse. This template packages that discipline so a fresh idea can be "plugged in" and built with
consistent discipline, and kept cheap to run. You describe the idea; the template's skills interview you,
decide and record a stack, generate enforced best-practice rules, scaffold a repo sized to the project, and
then drive a focused one-slice-at-a-time loop where every slice is specified, implemented, verified, and
committed before the next begins.

It is **not** a code generator or a framework. It generates *docs, rules, scaffolding, and config* — the
machinery that keeps an AI agent honest and in scope.

## Why

Agents are fast but undisciplined: they sprawl scope, over-comment, write oversized files, duplicate logic,
and spray shallow tests. This template fixes that at the source with two strict disciplines:

- **Professional code, not AI-slop** — self-documenting names, almost no comments, small files, no
  duplication, extract-to-shared at the rule of three. Enforced, not suggested.
- **Few, meaningful tests** — one test per named behaviour; extend existing tests instead of piling on;
  consolidate slow tests by user journey. A traceability gate catches shallow tests.

Everything is written to **port across models and stay cheap**: imperative, goal-first instructions with
critical constraints early, progressive disclosure (short skills, deep material in `references/`), and short
stable files that keep token cost low and prompt caching effective.

## Features

| | |
|---|---|
| **Ten workflow skills** | Gated bootstrap/adopt, researched best-practices setup, feature discovery, spec writing, slice implementation, verification, ADR authoring, and living-docs sync — each forces the agent to read and verify against your docs. |
| **Enforced standards** | An anti-slop coding standard, a test-discipline clamp, spec/ADR/docs standards, and a definition of done — all in `.claude/rules/`, as imperative `MUST`/`MUST NOT` directives. |
| **Researched per-stack rules** | After your stack is locked, `setup-best-practices` researches it and generates enforced `<stack>-standards.md` plus runnable lint/type/test config — current, not a stale curated library. |
| **A full doc stack** | Product vision → requirements → roadmap → architecture → data model → ADRs → backlog → per-slice specs, each with a template. |
| **Living memory** | A routing skill keeps `AGENTS.md` / architecture docs present-tense, so a fresh-context agent always knows what exists without re-reading everything. |
| **Harness-portable** | One canonical skill store in `.agents/skills/` plus a root `AGENTS.md`, the shared conventions most coding agents now read. No lock-in. |
| **Adaptive scaffold** | A small idea gets a flat `src/`; a genuine multi-service project gets `apps/<workstream>/` + shared contracts. No ceremony for tiny projects. |

## How it compares

There are already good spec-driven tools, and you may be better served by one of them. The main differences
are how you install them, what counts as one unit of work, and what they rely on to keep the agent in line
(as of December 2026).

| | This template | [Spec Kit](https://github.com/github/spec-kit) | [OpenSpec](https://github.com/Fission-AI/OpenSpec) | [BMAD Method](https://github.com/bmad-code-org/BMAD-METHOD) | [Superpowers](https://github.com/obra/superpowers) |
|---|---|---|---|---|---|
| **Setup** | "Use this template", then one bash script | `uv tool install specify-cli` (Python 3.11+) | Install script, npm (Node 22.20+) or Homebrew | `npx bmad-method` (Node 22+, uv) or a plugin marketplace | Plugin, installed separately in each tool |
| **Unit of work** | A slice: spec → implement → verify → commit | A feature: constitution, specify, plan, tasks, implement | A change folder: proposal, specs, design, tasks, then archive | Sized to the job, from a one-step build up to PRD, architecture and epics | Brainstorm → design → plan → subagent-run tasks |
| **Existing codebases** | `adopt-existing-project` writes baseline docs from the code; no retro-specs | Has a guide for existing projects | Designed for brownfield first | Supports greenfield and existing code | Works in any repo, since it's a plugin rather than a scaffold |
| **Tools** | Tested: Claude Code, Codex, OpenCode. Should work in [other AGENTS.md + Agent Skills tools](#tool-support) | 40+ integrations | 30+ tools | Tools that support skills (Claude Code, Codex, Cursor, …) | 15+ harnesses |
| **What keeps quality up** | Generated per-stack lint/type/test config, a one-test-per-behaviour rule, and runnable verification commands in every spec | A project constitution plus a converge step | Validate and verify commands for change specs | Specialist agents, plus an optional Test Architect module | Strict red-green TDD and review between tasks |
| **Updates** | None. Your project is a copy, so later improvements have to be pulled in by hand | Upgrade through the CLI | Upgrade through the CLI | Through the installer | Plugin update |

**Pick something else if:**

- you want a maintained CLI you can upgrade. Use Spec Kit or OpenSpec.
- most of your work is changes to a large existing codebase. OpenSpec's change folders were built for that.
- you're a team that wants PRDs, architecture and tickets shared across roles. That's BMAD's territory.
- you want long autonomous runs with subagents and strict TDD. Superpowers does that well.

**This template fits when** you're starting a project, or bringing one into a spec-driven setup, and you want
the repo itself to hold the rules: the stack decision written down as an ADR, lint/test config generated for that
stack, and every slice checked against its spec before it's committed. It's new, it has only been tested in
three tools, and there's no update channel. Weigh that before you adopt it.

## Quick start

**Option A — GitHub template (recommended).** Click **[Use this template](https://github.com/asad-haider/spec-driven-template/generate)**
→ *Create a new repository*. You get a clean repo with no upstream link and a fresh history. Then:

```bash
git clone https://github.com/<you>/<your-new-repo>
cd <your-new-repo>
bash scripts/sync-agent-skills.sh   # recreate the .claude/skills links (one time, after clone)
```

**Option B — manual clone with a fresh history:**

```bash
git clone https://github.com/asad-haider/spec-driven-template my-project
cd my-project
rm -rf .git && git init             # start your project's own history
bash scripts/sync-agent-skills.sh   # recreate the .claude/skills links (one time, after clone)
```

Then open the project in your agent and run the skills **by typing the slash command** (or asking the agent
to use the skill by name):

```
/bootstrap-project       # New idea, empty repo. Gated: interviews you, researches + decides the stack
                         # (writes ADR-0001), scaffolds to fit, seeds vision + backlog. Approve each phase.

/adopt-existing-project  # Existing codebase, no spec-driven setup. Gated: read-only surveys the code,
                         # confirms the profile, derives baseline docs + ADR-0001, seeds a thin backlog
                         # for NEW work only (no retro-specs). Approve each phase.

/setup-best-practices    # Researches your locked stack, generates enforced <stack>-standards.md rules
                         # + runnable lint/type/test config. Approve each rule file.
```

After that, build one slice at a time — each in a fresh session keeps context small and cheap:

```
start-workstream  →  discover-feature (new idea, no backlog row yet)  →  write-spec (if the slice has none)
                  →  implement-slice  →  verify-slice  →  sync-living-docs  →  commit
```

New here? Read [`docs/TEMPLATE_GUIDE.md`](./docs/TEMPLATE_GUIDE.md) first — it explains each step and why.

## How it works

<img src=".github/assets/workflow.png" alt="Once per project: bootstrap or adopt, then setup-best-practices. Every slice: write-spec, implement, verify, sync-docs, commit." width="100%">

```
clone → sync-agent-skills → /bootstrap-project (or /adopt-existing-project) → /setup-best-practices → per-slice loop
```

Skills live once in `.agents/skills/` (committed). `AGENTS.md` is the shared project guide, and the standards
in `.claude/rules/` are pointed to from it and from the skills. Claude Code reads skills from `.claude/skills/`
(links recreated by the sync script after a clone, since Windows junctions cannot be committed) and loads the
rules natively. OpenCode loads the rules through `opencode.jsonc`. Full detail:
[`docs/TEMPLATE_GUIDE.md`](./docs/TEMPLATE_GUIDE.md).

Run `bash scripts/check-template.sh` any time to confirm the invariants hold (skill/rule sizes, no domain
leakage, all skill links resolving).

## Tool support

**Tested:** Claude Code, Codex, OpenCode.

**Should work, untested:** these tools document support for both `AGENTS.md` and project skills in a folder
this repo provides. Cursor, GitHub Copilot, Gemini CLI, Windsurf, Antigravity, Amp, Factory Droid and Kilo
Code read `.agents/skills/`. Cline reads `.claude/skills/`, so run the sync script first. Gemini CLI reads
`GEMINI.md` by default; the included `.gemini/settings.json` points it at `AGENTS.md` instead.

Outside Claude Code and OpenCode, the rules in `.claude/rules/` are not loaded automatically. The agent reads
them because `AGENTS.md` and the skills tell it to. If you run a slice in another tool, an issue saying how it
went is very welcome.

## Contributing

Issues and PRs are welcome — see [`CONTRIBUTING.md`](./.github/CONTRIBUTING.md) and the
[Code of Conduct](./.github/CODE_OF_CONDUCT.md). If something looks off or you have an idea, open an issue
first so we can agree on shape.

## License

[MIT](./LICENSE) © asad-haider
