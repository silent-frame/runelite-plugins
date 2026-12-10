# 0008. How Bonzo's Trophy Wall saves its records

**Date:** 2026-12-10
**Status:** Accepted

## Context
Bonzo's Trophy Wall ([design](../designs/bonzos-trophy-wall.md)) keeps records for each account: per species, the biggest and smallest catch, a catch count and a count per tier; per big fish, the first one, a count and the species' catch count at the last one.

What makes this a decision rather than a detail:
- **It's hard to change later.** Once players have records, a new layout needs code that converts the old one without wiping anyone's trophy wall.
- **The species list will grow.** Later fishing activities add species, and display names may be reworded.
- **The plugin may only store data through `ConfigManager`.** File access is forbidden or sensitive under the Plugin Hub rules (`config/hub-rules/`).

How RuneLite's `ConfigManager` behaves, read from its source:
- `setRSProfileConfiguration` stores a value for the **current RuneScape profile**, which RuneLite keeps separately for each account and for Leagues, Deadman and beta worlds.
- A change only updates the copy in memory. `ConfigManager` writes changes to disk every 5 minutes, before a profile switch, and when the client closes, after plugins have shut down. If the player is logged into a RuneLite account, the same save uploads them to RuneLite's servers.
- Every change posts a `ConfigChanged` event that all plugins receive.

## Decision
Save each record as its own `ConfigManager` key, written the moment it changes, with a format number so later versions can convert old records:

```mermaid
flowchart LR
  catch["A catch changes<br/>one species record"] --> set["setRSProfileConfiguration<br/>one key, in memory"]
  set --> cm["ConfigManager saves to disk<br/>every 5 min, on profile switch,<br/>on client close"]
  cm -.->|"only if logged into<br/>a RuneLite account"| cloud["RuneLite's servers"]
```

- **Group:** `silentframe-bonzos-trophy-wall`, through `setRSProfileConfiguration` and `unsetRSProfileConfiguration` only, so every record belongs to one profile.
- **Keys:**
  - `format`: the layout's version number, starting at `1`.
  - `species.<id>`: one per species, for example `species.shark`.
  - `bigfish.<id>`: one per big fish, for example `bigfish.big-shark`.
- **Identifiers** are lowercase kebab-case, fixed forever, and never the display name. Tier names are stored the same way (`keeper`, `tall-tale`), and fishing areas as an identifier from the plugin's area table.
- **Values** are JSON objects written with the injected `Gson`:
  - a species holds its catch count, a count per tier, and its biggest and smallest catch, each with its weight, tier, date and area;
  - a big fish holds its count, the date and area of the first one, and the species' catch count at the last one.
- **Weights** are whole grams. Pounds and ounces or kilograms are only a display setting, so changing units never touches the records.
- **Dates** are calendar dates (`2026-04-03`), not times: the panel never shows a time, and a date says less about when someone plays.
- **No batching in the plugin.** Each change is written straight away; `ConfigManager` already batches the disk writes and uploads.
- **Reading and converting:** on startup and on every `RuneScapeProfileChanged` event, the plugin reads the current profile's keys. Unknown keys are ignored. If `format` is older than the plugin's, the plugin converts the records and writes the new number. If it's newer (the player went back to an older plugin version), the plugin leaves the records untouched, stops recording, and the panel asks the player to update.
- **Reset** unsets every one of the plugin's keys in the current profile, `format` included.

## Consequences
- **Simpler than the batching in the original design.** There's no pending batch, so a reset can't be undone by a late save, and a catch can't be written into another profile after a world hop: each write goes to the profile that's current at the moment of the catch. The design doc's section 6 changes to match.
- **A crash loses the same as before:** changes since `ConfigManager`'s last save, at most about 5 minutes.
- **Each catch sends one `ConfigChanged` event** to every plugin, every few seconds while fishing. Well-behaved plugins ignore other groups' events (as ours does with `ConfigGroups.isOwn`), so the cost is small, but it's the thing to watch.
- **The records stay small:** about 20 species and 3 big fish in version 1, a few hundred bytes each.
- **Converting is planned from day one,** so a later layout change is a conversion step rather than a wipe.
- **Reversibility:** changing the key names or the value layout means shipping conversion code and keeping it for good, because players update at different times. Revisit if the `ConfigChanged` traffic proves noticeable, or if the Plugin Hub review objects to the number of keys.

## Alternatives considered
- **One JSON block for every record:** each catch would rewrite everything, a single bad write would lose the whole trophy wall, and converting part of it is harder.
- **Batching in the plugin**, as the design first planned: `ConfigManager` already batches, and a second layer brought the reset and profile-switch problems the design review found.
- **A file of our own:** file access is forbidden or sensitive for Plugin Hub plugins, and a file wouldn't follow RuneLite's per-account profiles.
