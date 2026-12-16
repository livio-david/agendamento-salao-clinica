# ADR Standards (always on)

How Architecture Decision Records in `docs/decisions/adr/` are written. MADR-lite. Use the `write-adr` skill.

---

## When (ADR-WHEN)

- [ADR-001] MUST write an ADR when a decision has multiple plausible options and is costly to reverse, or when
  it affects interfaces/data/deployment/security/operations.
- [ADR-002] MUST NOT write an ADR for a trivial or easily-reversed implementation detail (avoids ADR rot).

## Form (ADR-FORM)

- [ADR-010] MUST use the template `docs/decisions/adr/TEMPLATE.md`: Status · Context · Decision · Consequences ·
  Alternatives considered · (Supersedes/Superseded-by).
- [ADR-011] MUST number sequentially: next ID = highest existing in the index + 1.
- [ADR-012] MUST add the ADR's row to `docs/decisions/adr/README.md` when created.

## Immutability & superseding (ADR-IMMUT)

- [ADR-020] MUST treat an Accepted ADR as immutable. NEVER inline-rewrite its decision.
- [ADR-021] MUST record a changed decision as a NEW superseding ADR that references the old one.
- [ADR-022] MUST update ONLY the old ADR's Status row to "Superseded by ADR-NNNN" — that is the single permitted
  edit to an accepted ADR.
- [ADR-023] MUST NOT re-litigate a settled ADR without new evidence; propose a superseding ADR instead.
