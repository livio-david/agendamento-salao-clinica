#!/usr/bin/env bash
# Enforce the template's invisible invariants: skill/rule sizes, description length,
# domain-neutrality, and that every .claude/skills link resolves. Exits non-zero on any violation.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

SKILL_MAX_LINES=500
RULE_MAX_LINES=140  # design target ~120; 20-line buffer for edge cases
DESC_MAX_CHARS=1536
# Domain terms from the template's origin project — must never leak into the generic template.
DOMAIN_RE='fashion|retailer|scrap(e|ing)|\bprice\b|observation|\boffer\b|catalogue'

fail=0
report() { echo "FAIL: $1"; fail=1; }

for skill in .agents/skills/*/SKILL.md; do
  [ -e "$skill" ] || continue
  lines=$(wc -l < "$skill")
  [ "$lines" -le "$SKILL_MAX_LINES" ] || report "$skill is $lines lines (> $SKILL_MAX_LINES)"
  desc=$(grep -m1 '^description:' "$skill" | sed 's/^description:[[:space:]]*//' || true)
  # A missing description is allowed (name defaults from dir); only an over-long one fails.
  [ "${#desc}" -le "$DESC_MAX_CHARS" ] || report "$skill description is ${#desc} chars (> $DESC_MAX_CHARS)"
done

for rule in .claude/rules/*.md; do
  [ -e "$rule" ] || continue
  lines=$(wc -l < "$rule")
  [ "$lines" -le "$RULE_MAX_LINES" ] || report "$rule is $lines lines (> $RULE_MAX_LINES)"
done

# Domain leak over tracked skills/rules/docs — gitignored working files (e.g. docs/superpowers/) are
# never scanned, so the template's own design notes can't trip the check. Example lines may mention anything.
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  scan_files=$(git ls-files -- .agents/skills .claude/rules AGENTS.md CLAUDE.md GLOSSARY.md README.md docs)
else
  scan_files=$(find .agents/skills .claude/rules AGENTS.md CLAUDE.md GLOSSARY.md README.md docs -type f 2>/dev/null)
fi
leak=$(printf '%s\n' "$scan_files" | grep -v '^$' | tr '\n' '\0' \
  | xargs -0 grep -InE "$DOMAIN_RE" 2>/dev/null | grep -viE 'example|e\.g\.' || true)
[ -z "$leak" ] || report "domain leak:
$leak"

linked_any=0
for link in .claude/skills/*; do
  [ -L "$link" ] || continue
  linked_any=1
  name="$(basename "$link")"
  [ -e "$link" ] || report ".claude/skills/$name is a dangling link"
  [ -d ".agents/skills/$name" ] || report ".claude/skills/$name has no matching store skill"
done

# A fresh clone has no links until sync-agent-skills runs; only check coverage once linking has happened.
if [ "$linked_any" -eq 1 ]; then
  for skill_dir in .agents/skills/*/; do
    name="$(basename "$skill_dir")"
    [ -L ".claude/skills/$name" ] || report ".agents/skills/$name has no .claude/skills link (run scripts/sync-agent-skills.sh)"
  done
fi

if [ "$fail" -ne 0 ]; then
  echo "check-template: VIOLATIONS found"
  exit 1
fi
echo "check-template: all invariants hold"
