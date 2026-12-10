# 0006. CI: cheap jobs, hardened against untrusted PRs

**Date:** 2026-12-09
**Status:** Accepted

## Context
- CI is the automatic gate that runs our checks before a person reviews a PR. With a contributor who can't yet judge code, it matters from day one.
- GitHub Actions minutes are limited on free accounts. Public repos get standard GitHub-hosted runners free; confirm on GitHub's billing docs before relying on it.
- A public repo also receives PRs from strangers, and their code runs in our CI.

## Decision
Two workflows, each one job on `ubuntu-latest`:
- `.github/workflows/check.yml` runs the checks.
- `.github/workflows/pr-title.yml` checks only that the PR title is a conventional commit (`CONTRIBUTING.md`, "Commit messages and PR titles"). It takes seconds, checks out nothing, and runs again when a title is edited.

**Frugal:**
- `check.yml` runs only on PRs and on pushes to `main`. No schedule, no matrix.
- It runs for docs-only changes too. Docs are where secrets and personal details most often leak, so skipping them would let a leak reach `main` before the leak check ever saw it.
- A newer commit cancels the older run (`concurrency`).
- `timeout-minutes: 15` stops a stuck run, and the Gradle cache is on.

**Hardened:**
- It is triggered by `pull_request`, never `pull_request_target`, so code from forks runs without access to any secrets.
- `permissions: contents: read` for `check.yml`, and no permissions at all for `pr-title.yml`.
- A PR's title is text written by whoever opens the PR, including strangers. `pr-title.yml` passes it in as an environment variable, never pasted into the script with `${{ }}`, where crafted text could run commands (script injection). It never prints the title either, because a log line starting with `::` is read as a workflow command.
- Every action is pinned to a full commit SHA, so a moved tag can't change what runs.
- Repo setting "Require approval for all outside collaborators": a stranger's PR runs nothing until the maintainer approves the run.

**`check.yml` steps:**
1. Gradle wrapper validation.
2. Temurin JDK 11 setup.
3. `./gradlew check`.
4. Pester tests for `tools/`.
5. A check that every PR commit's author and committer email is in `config/leak-check/allowed-commit-emails.txt`, as of the PR's base commit (ADR 0007).

## Consequences
- Low, predictable minutes use: one Linux job of a few minutes per push to a PR.
- Action SHAs are updated by monthly Dependabot PRs, limited to GitHub Actions.
- **Reversibility:** trivial.

## Alternatives considered
- **Skip docs-only changes (`paths-ignore`).** Saves a few minutes per docs PR, but the leak check would never see docs before they're public.
- **Check the PR title inside `check.yml`.** One workflow fewer, but fixing a title would rerun the whole Gradle check.
- **A Windows runner,** to match our PCs. Windows minutes cost twice as much on private repos and run slower; the checks don't depend on the OS.
