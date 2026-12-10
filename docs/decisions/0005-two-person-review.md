# 0005. Two-person review, with teaching built in

**Date:** 2026-12-09
**Status:** Accepted

## Context
- Two people build this repo: a maintainer with ops and security experience, and a contributor who is new to development. Both work with Claude Code.
- Code Claude writes can look right and still be wrong, and the contributor can't yet judge it alone.
- Everyone makes mistakes, including the maintainer.

## Decision
- Branch protection on `main` (free on public repos):
  - every change arrives through a PR
  - 1 approval is required, and a commit pushed after an approval needs a fresh one
  - stale approvals are dismissed
  - the CI check must pass
  - force pushes and deleting `main` are blocked
- GitHub doesn't let a PR's author approve it. So the maintainer approves the contributor's PRs, and the contributor approves the maintainer's.
- The maintainer is the final approver of the contributor's work, and does the merges and Plugin Hub releases.
- Teaching is part of review:
  - the PR template asks the author to explain the change in plain words and to say what they're unsure about
  - questions from reviews feed `docs/learning/glossary.md`
  - `CLAUDE.md` tells every Claude Code session to explain *why*
- A Claude Code review (`/code-review`) runs alongside human review as a second reviewer.

## Consequences
- Nothing reaches `main`, and so nothing reaches Plugin Hub, without a second person reading it.
- The contributor learns by reviewing the maintainer's PRs too, and often knows the game better, which helps the rules check.
- Merges wait for the other person, which is slower.
- **Reversibility:** trivial (repo settings).

## Alternatives considered
- **Either person approves the other's PRs, with no CI.** The contributor would be approving code they can't judge yet.
- **The maintainer merges without review.** Nobody would check the maintainer's work.
