# 0001. Record architecture decisions

**Date:** 2026-12-09
**Status:** Accepted

## Context
This repo is built by two people, one of them new to development, with help from Claude Code. Choices that are hard to undo need their reasons written down. Otherwise nobody can tell later whether a choice was deliberate or an accident, and nobody can safely change it.

## Decision
We record each hard-to-reverse or non-obvious choice as a short numbered ADR (architecture decision record) in `docs/decisions/`. Each ADR has Context, Decision, Consequences (including how hard it is to undo) and the alternatives we turned down.

## Consequences
- Reviewers and future Claude Code sessions can check a change against the decision it touches.
- A decision is changed by a new ADR that supersedes the old one. We don't edit old ADRs.
- **Reversibility:** trivial.
