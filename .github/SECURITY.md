# Security Policy

This repository is a documentation / configuration / prompt **template** — it ships no runtime service and
collects no data. The most likely "security" concerns are a secret accidentally committed, a script that
behaves unexpectedly on a fresh clone, or wording in a skill/rule that could lead an agent to do something
unsafe.

## Reporting a vulnerability

Please **do not** open a public issue for a sensitive report.

- Use GitHub's private vulnerability reporting: **Security → Report a vulnerability** on this repo, or
- Contact the maintainer directly via [@asad-haider](https://github.com/asad-haider).

Include what you found, how to reproduce it, and the impact you expect. You will get an acknowledgement, and
a fix or mitigation will be worked on as a priority.

## Scope

- **In scope:** committed secrets, unsafe shell in `scripts/`, skill/rule wording that reliably drives an
  agent to destructive or data-exfiltrating behavior, supply-chain issues in anything this template installs.
- **Out of scope:** what a *generated* project does after you bootstrap it — that lives in your repo, under
  its own stack and standards.
