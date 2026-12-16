#!/usr/bin/env bash
# Recreate .claude/skills/<name> links into the canonical store .agents/skills/<name>.
# The canonical store is committed; the .claude/skills links are gitignored (Windows
# junctions cannot be committed), so run this after a fresh clone. Offline, no Node.
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
CLAUDE_SKILLS="$REPO_ROOT/.claude/skills"
AGENTS_SKILLS="$REPO_ROOT/.agents/skills"

if [ ! -d "$AGENTS_SKILLS" ]; then
  echo "ERROR: Canonical skills directory not found: $AGENTS_SKILLS" >&2
  exit 1
fi

mkdir -p "$CLAUDE_SKILLS"

for skill_dir in "$AGENTS_SKILLS"/*/; do
  [ -d "$skill_dir" ] || continue
  name="$(basename "$skill_dir")"
  link="$CLAUDE_SKILLS/$name"

  if [ -L "$link" ]; then
    echo "skip (already linked): $name"
    continue
  fi

  if [ -e "$link" ]; then
    echo "ERROR: Stale real folder '$link' shadows the canonical skill; delete it and re-run." >&2
    exit 1
  fi

  ln -s "../../.agents/skills/$name" "$link"
  echo "linked: $name"
done

echo ""
echo "Skills sync complete:"
for link in "$CLAUDE_SKILLS"/*/; do
  [ -e "$link" ] || continue
  name="$(basename "$link")"
  echo "  $name -> $(readlink "$CLAUDE_SKILLS/$name")"
done
