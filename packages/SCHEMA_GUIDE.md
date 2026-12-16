# Contracts (`packages/`)

The cross-component data contract — JSON Schema — when the project has components that exchange records (e.g.
a producer and a consumer in a multi-workstream project). Docs describe; schemas define. If code and a schema
disagree, the schema is right.

## When to add schemas here

- Only when two components exchange a record and must agree on its shape. A single-app project with no internal
  contract boundary may never need this folder — that is fine; do not add ceremony it doesn't need.

## How

- One `*.schema.json` per record type, named for the record (`<record>.schema.json`).
- Code derives its types from the schema (generate or hand-write to match) — it never redefines the shape.
- Every producer has a test re-validating an emitted record against its schema; every consumer tests rejection
  of a non-conformant record (testing-standards TST-050).
- Keep fixtures under `packages/fixtures/` for tests to share.

`bootstrap-project` creates schema files here only if the project is multi-component with a real contract.
