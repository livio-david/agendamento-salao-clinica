---
name: write-adr
description: Use when a consequential architectural decision arises (multiple plausible options, costly to reverse, affects interfaces/data/deployment/security). Writes a MADR-lite ADR, auto-numbered, immutable, with superseding instead of inline rewrites.
---

# Write an ADR

Record a consequential decision as an immutable Architecture Decision Record. Follow
[adr-standards.md](../../../.claude/rules/adr-standards.md).

## 1. Confirm it needs an ADR

Write one only if the decision has multiple plausible options AND is costly to reverse, or it affects
interfaces/data/deployment/security/operations. A trivial, easily-reversed detail does NOT get an
ADR (that causes ADR rot) — it belongs in a spec or the code.

**ADR-0001 (the technology stack) is special:** it anchors every later decision and `setup-best-practices`
reads it to generate all stack rules. Once Accepted it is immutable — NEVER edit an accepted ADR-0001; a stack
change gets a new superseding ADR explaining what changes and why. Once `bootstrap-project` or
`adopt-existing-project` has finished, `setup-best-practices` comes next.

## 2. Pick the next number

Read `docs/decisions/adr/README.md`. The next ID = the highest existing ADR number + 1, zero-padded to four
digits (e.g. `0007`).

## 3. Write the ADR

Copy `docs/decisions/adr/TEMPLATE.md` to `docs/decisions/adr/NNNN-<kebab-slug>.md` and fill:
- **Status:** `Accepted` (or `Proposed` if still under discussion).
- **Context:** the forces — problem, constraints, why now. Facts, not opinions.
- **Decision:** the choice in one or two sentences, active voice.
- **Consequences:** what gets easier and harder; the costs accepted.
- **Alternatives considered:** each rejected option + one line why.

## 4. Index it

Add one row to the table in `docs/decisions/adr/README.md`: `| NNNN | <decision> | <Status> |`.

## 5. Superseding (when this changes an earlier decision)

- Do NOT inline-rewrite the old ADR.
- In this ADR, add "Supersedes ADR-MMMM."
- Edit ONLY the old ADR's Status row to "Superseded by ADR-NNNN" — the single permitted edit to an accepted ADR.
- Update the old ADR's index row Status to match.

Never re-litigate a settled ADR without new evidence — propose a superseding ADR instead.
