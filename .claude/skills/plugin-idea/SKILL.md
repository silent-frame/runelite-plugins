---
name: plugin-idea
description: Turn a RuneLite plugin idea into a design doc in docs/designs/, checking first whether a plugin like it already exists and whether it follows Jagex's and RuneLite's rules. Use whenever someone proposes a new plugin or a big new feature, before any plugin code is written.
---

# Plugin idea → design doc

You're running the design gate for a plugin idea. The goal is a design doc in `docs/designs/<plugin-name>.md`, made from `docs/plugin-design-template.md`, and opened as a PR **with no plugin code**. Explain each step in plain words as you go: the person may be new to development.

## Steps
1. **Understand the idea.** Ask what the player would see and when it helps, until you can write section 1 of the template in a few sentences. Agree on a lowercase-kebab-case name.

2. **Search for prior art before anything else.** Search all three sources and record the exact URLs:
   - https://runelite.net/plugin-hub: search the idea's key words and likely tags.
   - https://github.com/runelite/plugin-hub/tree/master/plugins: descriptor file names. For a likely match, open the descriptor file, follow its `repository=` link, and read that plugin's README.
   - https://github.com/runelite/runelite/tree/master/runelite-client/src/main/java/net/runelite/client/plugins: RuneLite's built-in plugins, which players already have.

   **If an existing plugin already does what the idea does, stop.** Tell the person which plugin, with the link to its source, and what overlaps. Suggest offering any missing feature to that plugin's author instead. Don't write a design for a duplicate.

3. **Check the rules.** Go through sections 3 and 4 of the template against `docs/rules-reference.md`. Re-read the Jagex guidelines page if the idea touches combat, bosses, PvP, menus or interfaces. **Any "yes" stops the design.** Say which rule and why, plainly. Treat "acts like" a forbidden feature as forbidden. Never suggest a workaround that keeps a forbidden effect.

4. **Sensitive APIs and data flows.** List which entries from `config/hub-rules/sensitive.txt` the plugin would need, and why. Prefer designs that need none. Network access needs its own ADR, so flag it.

5. **Coexistence.** Fill in section 7: own config group, no consumed events or changed menu entries unless essential, and everything undone when the plugin is turned off.

6. **Write and open it.**
   - Write `docs/designs/<plugin-name>.md` with Status "Proposed", on a branch `docs/design-<plugin-name>`.
   - Run the check command (`.\tools\Invoke-Gradle.ps1 check`): the leak check covers docs too.
   - Open a PR whose description summarizes the prior-art result and the rules check.
   - Don't merge it. The maintainer approves designs.

## Never
- Write plugin code, or run `newPlugin`, before the design PR is merged.
- Soften a rules finding to let the idea through.
- Put personal details, paths or emails in the design doc.
