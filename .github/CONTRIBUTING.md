# Contributing

Thanks for considering a contribution. This repo is a **template**: its "source code" is the skills
(`.agents/skills/`), the enforced rules (`.claude/rules/`), the doc stack (`docs/`), and the harness wiring.
Contributions that make the template clearer, more portable, or more disciplined are very welcome.

## Ways to help

- **Report a problem** — a skill that misfires, a rule that's ambiguous, a step that fails on a fresh clone,
  or a harness (Claude Code / Codex / OpenCode) quirk. Open an issue with the template above.
- **Propose an improvement** — a sharper rule, a new workflow skill, better bootstrap/adopt phases, or docs
  that read more clearly. Open a feature-request issue first so we can agree on shape before you build it.
- **Fix docs** — typos, broken links, and unclear wording are always fair game; send a PR directly.

## Ground rules this repo holds itself to

The template enforces a few disciplines on the projects it generates, and it holds *itself* to the same bar:

- **Docs describe the present, never a changelog.** No "added X / now also Y / changed from A to B" lines, no
  dated entries, no ticket IDs in prose. Git history is the changelog. (See `.claude/rules/agents-md-standards.md`.)
- **No domain leakage.** The template is domain-neutral. Keep example-only wording clearly labelled as an example.
- **Skills stay small.** Each `SKILL.md` is ≤ 500 lines; deep material lives one level deep in `references/`.
- **Rules stay small.** Each `.claude/rules/*.md` stays within the size budget and uses the imperative
  `MUST`/`MUST NOT` directive shape — no prose essays, no tutorial code.

## Before you open a PR

1. Run the self-linter and make sure it passes:

   ```bash
   bash scripts/check-template.sh
   ```

   It checks skill/rule sizes, description length, domain-neutrality, and that every `.claude/skills` link resolves.

2. Keep the change to one reviewable concern. Small, focused PRs get merged faster.
3. Describe the *why* in the PR body (the PR template prompts you).

## Local setup

```bash
git clone https://github.com/asad-haider/spec-driven-template
cd spec-driven-template
bash scripts/sync-agent-skills.sh   # recreate the .claude/skills links after cloning
```

By contributing, you agree that your contributions are licensed under the repository's
[MIT License](../LICENSE).
