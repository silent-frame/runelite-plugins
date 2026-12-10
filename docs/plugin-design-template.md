# Plugin design template

Copy this to `docs/designs/<plugin-name>.md` and fill it in **before writing any plugin code**. The `/plugin-idea` Claude Code skill walks through it. A design is approved when the maintainer approves the PR that adds it. A plugin with a UI then gets a second PR that fills in section 9. Only when both have merged does `newPlugin` run.

---

# <Display name> (`<plugin-name>`)

**Status:** Proposed | Approved | Rejected
**Date:** YYYY-MM-DD

## 1. What it does, for players
One paragraph: the problem it solves and what the player sees.

## 2. Existing plugins: does this already exist?
Search all three, and record what you searched for and the exact links you found:
- [ ] Plugin Hub listing: https://runelite.net/plugin-hub (search by name and by tags)
- [ ] Plugin Hub descriptor files: https://github.com/runelite/plugin-hub/tree/master/plugins
- [ ] RuneLite's built-in plugins: https://github.com/runelite/runelite/tree/master/runelite-client/src/main/java/net/runelite/client/plugins

| Existing plugin | Link to its source | What it does | Overlap with ours |
|---|---|---|---|

**If an existing plugin already does this, stop here.** Record it and don't build ours. A small missing feature is better offered to that plugin's author.

## 3. Jagex rules check
Against [docs/rules-reference.md](../rules-reference.md). Answer each; any "yes" stops the design.
- [ ] Does it predict or indicate a boss, raid or wave mechanic (attacks, projectiles, timing, where to stand)?
- [ ] Does it tell the player which prayer to use, or count attacks, in combat?
- [ ] Does it add a menu entry that sends an action to the server, or change PvP attack options?
- [ ] Does it unhide interface components, or move or resize click zones?
- [ ] Does it give PvP information about other players (freezes, scouting, clan members)?
- [ ] Does it automate input or type into the chatbox?
- [ ] Does it act like anything above, even if not named there?

## 4. RuneLite rejected-features check
- [ ] Is it on the rejected or not-considered list?
- [ ] Does it depend on a paid external service?
- [ ] Does it change core RuneLite UI or another plugin's settings?

## 5. Sensitive APIs it will need
List each entry it will add to `sensitive-apis.txt`, with the reason. "None" is the best answer.

## 6. Data flows
- Network: none / <hosts, what is sent, why> (network needs its own ADR)
- Files: none (settings go through ConfigManager)
- Personal data shown, stored or logged: none / <what>

## 7. Coexistence with other plugins
- Config group: `silentframe-<plugin-name>`
- Events it consumes, menu entries it changes, input it listens to: none / <what and why>
- What happens when it's turned off mid-game: everything removed by `PluginLifecycle`

## 8. Open questions

## 9. UI design
Leave this out of the first PR. If the plugin has a UI (a panel, an overlay, or lines a character speaks), a follow-up PR fills it in once the idea is approved: sketches of each view, how it behaves, the look, the icon, and any character's lines in full.
