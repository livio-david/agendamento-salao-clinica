$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$claudeSkills = Join-Path $repoRoot '.claude\skills'
$agentsSkills = Join-Path $repoRoot '.agents\skills'

if (-not (Test-Path -LiteralPath $agentsSkills -PathType Container)) {
  throw "Canonical skills directory not found: $agentsSkills"
}
New-Item -ItemType Directory -Force -Path $claudeSkills | Out-Null

# .agents/skills is the canonical store; Codex and OpenCode read it natively.
# Claude Code reads only .claude/skills; junctions there are gitignored - run this after a fresh clone.

Get-ChildItem -LiteralPath $agentsSkills -Directory | ForEach-Object {
  $name = $_.Name
  $link = Get-Item -LiteralPath (Join-Path $claudeSkills $name) -ErrorAction SilentlyContinue
  if ($link -and $link.LinkType) { return }
  if ($link) {
    throw "Stale real folder '$claudeSkills\$name' shadows the canonical skill; skills are edited under .agents\skills - delete the folder and re-run."
  }
  New-Item -ItemType Junction -Path (Join-Path $claudeSkills $name) -Target $_.FullName | Out-Null
}

Write-Host 'Skills sync complete:'
Get-ChildItem -LiteralPath $claudeSkills -Directory | ForEach-Object {
  Write-Host "  $($_.Name): junction -> $($_.Target)"
}
