# Releasing a plugin to Plugin Hub

The maintainer releases. Background: [ADR 0002](decisions/0002-monorepo-and-hub-branches.md).

## Before the first release of any plugin
- The names are final: GitHub organization `silent-frame`, Java packages under `io.github.silentframe`, config groups `silentframe-<plugin>` (`gradle.properties`).
- After the first release, changing the config group prefix loses players' settings, so it stays as it is.

## Each release
1. On an up-to-date `main` with a clean working tree, run the check command (see README "How to test").
2. In the plugin's `CHANGELOG.md`, rename "Unreleased" to the version and date, in a PR. Entries say what changed for players, in public-safe words (CONTRIBUTING.md, "Changelogs").
3. Dry run:
   ```powershell
   .\tools\Publish-HubBranch.ps1 -Plugin <name> -WhatIf
   ```
   This prints the split commit and the descriptor file text without pushing.
4. Publish: run the same command without `-WhatIf`. It points `hub/<name>` at the split and pushes it.
5. In your fork of the `runelite/plugin-hub` repo, on a new branch, create or update `plugins/<name>` with the printed text. Open a PR to `runelite/plugin-hub`.
6. If Plugin Hub's checks ask for changes, fix them on `main` through a normal PR, then repeat steps 3-5 and update the same plugin-hub PR. Plugin Hub asks for one PR per submission.

## If Plugin Hub can't fetch the hub/<name> commit
Fall back to a mirror repo per plugin (ADR 0002): create an empty public repo `<name>`, push the split to its `main`, and point the descriptor file's `repository=` at it.
