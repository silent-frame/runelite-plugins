# 0003. Shared code is copied into each plugin, under the plugin's own package

**Date:** 2026-12-09
**Status:** Accepted

## Context
- Our plugins use **standard build mode** (`build=standard`). In that mode Plugin Hub's packager ignores our Gradle files. It compiles only the plugin's `src/main/java`, `src/main/resources` and `lombok.config`, with only the RuneLite client, Lombok and JetBrains annotations as libraries.
- So a plugin can't depend on a shared folder or a shared library jar.
- Every installed plugin runs inside the same RuneLite client. If two of our plugins shared the same classes, one plugin's state could affect the other.
- We also chose standard build mode because Plugin Hub reviewers then see no custom build steps, and any extra library would need their manual review.

## Decision
- `commons/` is the single source of shared code. Package: `<pluginPackagePrefix>.commons`.
- The Gradle task `syncCommons` copies commons into each plugin at `src/main/java/<plugin package>/commons/`. It renames the package to the plugin's own and adds a "generated, do not edit" header.
- The Gradle task `verifyCommons` (part of `check`) fails if a plugin's copy differs from commons, has extra files, or is missing one.
- A new plugin gets its copy from `newPlugin`.

```mermaid
flowchart LR
  commons["commons/<br/>package io.github.silentframe.commons"] -->|"syncCommons: copy,<br/>rename package, add header"| a["plugins/loot-notes<br/>package ...lootnotes.commons"]
  commons -->|syncCommons| b["plugins/other-plugin<br/>package ...otherplugin.commons"]
  a -.->|"verifyCommons:<br/>must match"| commons
  b -.->|verifyCommons| commons
```

## Consequences
- Each plugin builds alone, exactly as Plugin Hub's packager builds it. `verifyStandaloneBuild` proves this on every `check`.
- Two of our plugins never share a class.
- Plugin Hub reviewers see commons as plain source inside each plugin.
- A fix in commons means running `syncCommons` and releasing every plugin that should get it. An unreleased plugin just picks it up.
- Commons must stay small and dependency-free. Everything in it ships inside every plugin.
- **Reversibility:** moderate, because every plugin's copy has to change. Revisit if Plugin Hub adds support for shared libraries.

## Alternatives considered
- **Publish commons as a library.** Plugin Hub reviewers would have to verify it by hand on every change, and they discourage new dependencies.
- **Compile commons straight from `commons/` and copy it in only at release.** Then the code we test would differ from the code we ship.
