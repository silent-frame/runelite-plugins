# 0007. Keeping secrets and personal details out of the public repo

**Date:** 2026-12-09
**Status:** Accepted

## Context
This repo is public from day one, and anything committed stays in git history for good. The realistic ways something private leaks are:
- a secret file committed by accident
- a secret pasted into a file
- machine details (user folders, PC names) in docs or scripts
- **the author email in every commit**
- build tools that upload machine details (Gradle build scans)
- logs and screenshots attached to issues
- plans and AI session notes committed as docs

We still want to commit `CLAUDE.md`, ADRs and design docs. They hold reasoning, not machine details, and they show how deliberately this project is built.

## Decision
Layered controls. Each layer catches what the one before it misses. Where a layer sits matters: a pushed branch is public even before its PR is merged, so the layers on our own PCs and at the push are the ones that prevent a leak. CI and review catch it early, but after it's already public.

```mermaid
flowchart LR
  subgraph pc["On our PCs: still private"]
    gi[".gitignore<br/>secret files never staged"] --> scan["verifyNoLeaks<br/>paths, contents, personal words"]
  end
  scan --> push["GitHub push protection<br/>refuses known secret formats"]
  subgraph gh["On GitHub: already public"]
    ci["CI<br/>verifyNoLeaks again,<br/>commit email allowlist"] --> review["Review<br/>a person reads the diff"]
  end
  push --> ci
```


1. **`.gitignore`** for secret files, logs, the toolchain, and personal files (`.local/`, `.leakcheck-local.txt`, `CLAUDE.local.md`, `.claude/settings.local.json`).
2. **`verifyNoLeaks`** (part of `check`) on every file git would commit, tracked or new:
   - **Path allowlist** (`config/leak-check/allowed-paths.txt`). A file outside it fails, so new kinds of file are caught.
   - **Content rules** (`LeakScanner.java`): private keys, GitHub, AWS and Slack tokens, quoted secrets, drive paths, home folder paths, email addresses other than noreply ones, and Gradle build scan settings.
   - **Personal words:** each person's git-ignored `.leakcheck-local.txt` lists their own username, PC name and real name. That list is never committed.
   - Problems name the file, line and rule, never the matched text, so CI logs don't repeat a secret.
3. **Commit identity.** Contributors may publish under a pseudonym, and the repo is set up so one person's identities can't mix:
   - `tools/Set-RepoIdentity.ps1` sets this repo's git name and noreply email.
   - With `-SshKeyPath`, it also pins the SSH key this repo pushes and signs with. A signed commit carries its public key, and GitHub publishes every account's public keys, so signing with another account's key would link the two accounts.
   - CI accepts only the commit emails listed in `config/leak-check/allowed-commit-emails.txt`, as of the PR's base commit, so a PR can't approve its own new address.
   - Each person turns on "Keep my email address private" and "Block command line pushes that expose my email" in GitHub's email settings.
4. **GitHub secret scanning with push protection** (free on public repos): GitHub refuses a push containing a known secret format, even if every local check was skipped.
5. **Habits:** never attach raw RuneLite logs or uncropped screenshots, and keep plans and notes outside the repo or in `.local/`.

## Consequences
- A new file type needs a reviewed line in the allowlist.
- Docs avoid writing real paths, emails or names. They describe them in words instead.
- The content rules catch common formats, not every possible secret. Layer 4 and review remain.
- **Reversibility:** trivial for the checks. A leak that reaches GitHub is not reversible: rewriting history doesn't recall clones, so the secret must be rotated.
