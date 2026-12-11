# 0008. How Bonzo's Trophy Wall saves its records

**Date:** 2026-12-10
**Status:** Accepted

## Context
Bonzo's Trophy Wall ([design](../designs/bonzos-trophy-wall.md)) keeps records for each account: per species, the biggest and smallest catch, a catch count and a count per tier; per big fish, the first one, a count and the species' catch count at the last one.

What makes this a decision rather than a detail:
- **It's hard to change later.** Once players have records, a new layout needs code that converts the old one without wiping anyone's trophy wall.
- **The species list will grow.** Later fishing activities add species, and display names may be reworded.
- **The plugin may only store data through `ConfigManager`,** RuneLite's settings store. File access is forbidden or sensitive under the Plugin Hub rules (`config/hub-rules/`).

How `ConfigManager` behaves, read from RuneLite's source:
- `setRSProfileConfiguration` stores a value under the **RuneScape profile** that's current when it's called. RuneLite keeps one RuneScape profile for each account, and separate ones for Leagues, Deadman and beta worlds. All of them live together in one store in memory.
- A change only updates that store in memory. `ConfigManager` writes the store to disk every 5 minutes, when the player switches between RuneLite's own settings profiles (a different thing from RuneScape profiles), and when the client closes. If the player is logged into a RuneLite account, the same save uploads it to RuneLite's servers.
- **Switching RuneScape profiles saves nothing, and needs to save nothing.** A world hop or account switch only sends a `RuneScapeProfileChanged` event (the event RuneLite sends when you switch to another account or game mode). Every profile's records are already in the same store, filed under that profile.
- **The save on close runs on the `ClientShutdown` event,** after plugins have handled that event. A plugin's own `shutDown()` isn't called when the client closes, so nothing the plugin must save can wait for it.
- Every change posts a `ConfigChanged` event that every plugin receives, ours included.

## Decision
Save each record as its own `ConfigManager` key, written the moment it changes, with version numbers so later versions can convert old records safely:

```mermaid
flowchart LR
  catch["A catch changes one or two<br/>records (two for a big fish)"] --> set["setRSProfileConfiguration<br/>one key each, in memory,<br/>under the current RuneScape profile"]
  set --> cm["ConfigManager saves to disk<br/>every 5 min and on close"]
  cm -.->|"only if logged into<br/>a RuneLite account"| cloud["RuneLite's servers"]
```

- **Group:** `silentframe-bonzos-trophy-wall`, through `setRSProfileConfiguration` and `unsetRSProfileConfiguration` only, so every record belongs to one RuneScape profile.
- **Keys:**
  - `format`: the layout's version number, starting at `1`.
  - `species.<id>`: one per species, for example `species.shark`.
  - `bigfish.<id>`: one per big fish, for example `bigfish.big-shark`.
- **Identifiers** are lowercase kebab-case, fixed forever, and never the display name. Tier names are stored the same way (`keeper`, `tall-tale`), and fishing areas as an identifier from the plugin's area table.
- **Values** are JSON objects (JSON is a plain-text format for structured data), written with the `Gson` library that RuneLite injects into plugins. Each value carries its own layout version, `v`:
  - a species holds its catch count, a count per tier, and its biggest and smallest catch, each with its weight, tier, date, area and order number;
  - a big fish holds its count, the date and area of the first one, and the species' catch count at the last one.
- **Weights** are whole milligrams. The smallest species weigh only a few grams, and their range is split into seven tier slices, so grams would round different tiers to the same weight. Pounds and ounces or kilograms are only a display setting, so changing units never touches the records. How weights are rounded for display is settled with the size ranges (design open question 3).
- **Dates** are the player's local calendar date (`2026-04-03`), with no time of day: the panel never shows a time, and a date reveals less about when someone plays.
- **Order numbers:** each record also stores the account's total catches, across all species, at the moment it was set. That total only ever goes up, so it orders records set on the same day for the "most recent record" sort, with no extra key.
- **No batching in the plugin.** Each change is written straight away; `ConfigManager` already batches the disk writes and uploads.
- **New profiles:** a profile with no `format` key has no records yet. The plugin writes `format` together with the first record.
- **Reading and converting:** on startup and on every `RuneScapeProfileChanged` event, the plugin reads the current profile's keys, and ignores any it doesn't know.
  - Conversion works value by value, using each value's own `v`, so a value that's already converted is left alone. A timed save in the middle of a conversion, followed by a crash, is therefore harmless: the next startup finishes the job.
  - `format` is written last, once every value is converted.
  - If `format` is newer than the plugin understands (the player went back to an older plugin version), the plugin leaves the records untouched, stops recording, and the panel asks the player to update.
- **Reset** lists every key the plugin has saved for the current profile (`ConfigManager.getRSProfileConfigurationKeys` with the plugin's group) and unsets them all, `format` included. That clears keys from any version, even ones this version doesn't know, so reset is safe even when the records are newer than the plugin.
- **Our own `ConfigChanged` handler skips record changes.** Records are saved per RuneScape profile and settings aren't, so the handler ignores every event for our group that names a profile. Without this, the plugin would react to its own writes on every catch, and about 25 times in a row on a reset.
- **A negative count is shown as 0.** A big fish writes two keys, and a crash between the two saves could leave "catches since your last" at -1.

## Consequences
- **Simpler than the batching in the original design.** There's no pending batch, so a reset can't be undone by a late save, and a catch can't be written into another profile after a world hop: each write goes to the profile that's current at the moment of the catch. The design doc's section 6 changes to match.
- **A crash loses the same as before:** changes since `ConfigManager`'s last save, at most about 5 minutes.
- **Each catch sends one `ConfigChanged` event, two for a big fish,** to every plugin, every few seconds while fishing. Well-behaved plugins ignore other groups' events, and ours skips its own record events, so the cost is small, but it's the thing to watch.
- **The records stay small:** about 20 species and 3 big fish in version 1, a few hundred bytes each.
- **Converting is planned from day one,** value by value, so a later layout change is a conversion step rather than a wipe, and a crash can't leave it half done for good.
- **Reversibility:** changing the key names or the value layout means shipping conversion code and keeping it for good, because players update at different times. Revisit if the `ConfigChanged` traffic proves noticeable, or if the Plugin Hub review objects to the number of keys.

## Alternatives considered
- **One JSON block for every record:** each catch would rewrite everything, a single bad write would lose the whole trophy wall, and converting part of it is harder.
- **Batching in the plugin**, as the design first planned: `ConfigManager` already batches, and a second layer brought the reset and profile-switch problems the design review found.
- **A file of our own:** file access is forbidden or sensitive for Plugin Hub plugins, and a file wouldn't follow RuneLite's RuneScape profiles.
- **A version number only in `format`:** a save in the middle of a conversion could leave some values converted under an old `format`, and the next startup would convert them twice.
- **Whole grams:** too coarse for the smallest species, as above.
