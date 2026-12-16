# Discovery handbook

The question bank + research shape for `discover-feature`. Goal: understand a feature well enough that the
backlog row and the approach rest on real intent and real code — not a guess. Ground to cover, not a script to
read aloud.

## Rules of the interview

- **One question at a time.** Wait for the answer; build the next question on it.
- **Pair every question with a recommendation** — your best guess + a one-line why, so the human corrects rather
  than starts from blank.
- **Confirm, don't re-ask.** Phase 1 already read the architecture, glossary, and backlog. If orientation
  answered something, confirm it in one line instead of asking.
- **Multiple choice when you can.** Offer 2–4 concrete options with trade-offs over an open-ended prompt once you
  know the WHY. Keep the conversation moving.
- **Plain language**, matched to the human's vocabulary. No process jargon.

## Ground to cover (territory, not order)

- **Problem & who has it** — the concrete problem in one sentence (not a solution), and the user/role it hurts.
- **Current behaviour** — how this is handled today in the product, and the pain with it. Prefer facts from
  Phase 1's read over asking.
- **Shape of the change** — is this a new capability, an extension of an existing one, or a refactor/migration?
- **Scope & non-goals** — what "done" means for this feature, and explicitly what is out of scope.
- **Integration points** — which existing components, APIs, or data this touches (grounded in the Phase 1 read).
- **Data impact** — does it add/change entities, shapes, or invariants? (Feeds `DATA_MODEL.md` + `packages/`.)
- **Constraints** — platform, performance, compliance, timeline that bound the approach.

## Decomposition & scope discipline

- **Decomposition check (before detail questions).** If the idea is several independent subsystems, flag it at
  once, propose a split, and agree which piece to discover first. One discovery = one cohesive feature/epic.
- **YAGNI push-back.** Ask "needed in the first version, or nice-to-have?" and "can we ship without it and add
  later?" If the human insists, keep it but note the trade-off.

## Research shape (Phase 3)

The dated note `docs/research/<feature>-discovery.md` has two parts; keep it compact (aim ≤200 lines).

**External findings.** Current best practice / prior art / library capability for this feature, via the tool
ladder in `../setup-best-practices/references/research-howto.md`. State the tool used. One concept per query.
Prefer official sources. Never fabricate a version, flag, or "recommended" setting — unknown stays unknown.

**Codebase map — what exists today, not what should.** Every factual claim ends with a `file:line` citation; a
claim with no citation is a guess — drop it or move it to Open Questions. Map each relevant concern:

| Concern | Existing solution (file:line) | Decision | Driving requirement |
|---|---|---|---|
| <e.g. auth> | <where it lives now> | reuse / modify / delete / new | <the present need> |

Decision is only `reuse`, `modify`, `delete`, or `new`. Every `new` must map to a present requirement — a
hypothetical future consumer does not qualify. List anything unverified under "Open Questions" and anything you
did not inspect under "Not Investigated".

## Approaches (Phase 4)

Present 2–3, each with: a one-line architecture sketch, pros, cons, and a rough complexity estimate. The first
approach keeps the existing architecture and makes the smallest correct change; present broader ones only when a
real requirement makes their extra cost worth it. Lead with your recommendation and why it wins. A consequential
choice among them becomes an ADR (via `write-adr`) before routing to the backlog.

## Output of the skill

Updated `docs/backlog/BACKLOG.md` (an epic if warranted + stories with stable IDs and observable AC summaries),
a dated research note, and an ADR if a consequential decision was made. The spec is NOT written here — the first
new story is handed to `write-spec`.
