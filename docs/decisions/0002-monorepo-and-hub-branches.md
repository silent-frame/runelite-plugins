# 0002. One repo for all plugins; each plugin released from its own hub branch

**Date:** 2026-12-09
**Status:** Accepted

## Context
- We want every plugin in one repo, so they share one build, one CI setup and one set of docs.
- Plugin Hub publishes a plugin from a **descriptor file**: `plugins/<name>` in the `runelite/plugin-hub` repo. It holds `repository=` (a clone URL) and `commit=` (a full commit hash).
- **Plugin Hub's packager** is the program that clones the repo at that commit and builds it. It always builds from the repo's top folder. The descriptor file has no key for a subfolder (source: `runelite/plugin-hub-tooling`, `Plugin.java` and `Packager.java`).

## Decision
- Each plugin lives in `plugins/<name>/` on `main`.
- To release one, `tools/Publish-HubBranch.ps1` runs `git subtree split --prefix plugins/<name>`. That git command builds a history containing only that folder, with the folder's contents at the top.
- The script points the branch `hub/<name>` at the result and pushes it.
- The plugin's descriptor file names this repo and a commit on `hub/<name>`.

```mermaid
flowchart LR
  main["main: plugins/foo, plugins/bar"] -->|git subtree split| hubfoo["hub/foo: contents of plugins/foo"]
  hubfoo -->|commit hash| desc["runelite/plugin-hub: plugins/foo descriptor file"]
```

## Consequences
- One build setup, one CI setup, one set of docs. A fix that touches several plugins lands in one PR.
- Releasing needs a step, run by a maintainer (see `docs/release.md`).
- Commits on `hub/<name>` are made by git, not by a person, so they are unsigned.
- `git subtree split` is deterministic: the same `main` history always gives the same split commits, so each release only adds new commits.
- Each plugin folder must work as a repo's top folder: its own `README.md`, `LICENSE` and `runelite-plugin.properties`. `verifyPluginLayout` checks this.
- **Not yet verified:** that the Plugin Hub packager can fetch a commit that exists only on a non-default branch. The first submission tells us. If it can't, `Publish-HubBranch.ps1` pushes the same split to a separate per-plugin mirror repo instead, and the descriptor file names that repo.
- **Reversibility:** cheap. The fallback above changes only the release script.

## Alternatives considered
- **A separate repo per plugin.** This is the simplest fit for Plugin Hub, but the build setup, CI workflow and docs would be repeated in every repo and drift apart.
- **One jar with several plugin classes** (`plugins=` lists several). Users couldn't install the plugins one at a time, and a problem in one would pull all of them from Plugin Hub.
