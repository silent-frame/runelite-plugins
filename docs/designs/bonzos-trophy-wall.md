# Bonzo's Trophy Wall (`bonzos-trophy-wall`)

**Status:** Proposed
**Date:** 2026-12-10

## 1. What it does, for players
Every angler has a tale about the one that got away, and the fish gets bigger every time it's told. Bonzo's Trophy Wall gives those tales a witness.

In the Fishing Contest quest, Bonzo judges the contest: he takes your entry fee and hands over the Fishing trophy for a giant carp. In this plugin, the grizzled old sea dog never stopped judging. Every fish you catch comes off the hook with its own size and weight, drawn by luck from a realistic range for its species.

Most catches are ordinary. A rare few turn out to be Keepers or Specimens. The game's own big fish count as Genuine. Rarer and bigger still are the Monsters, Legends and Tall Tales, fish that outgrow even the game's "enormous" ones.

A side panel is your trophy wall: your biggest and smallest catch of each species, with the date and the place you caught it, and how many of each tier you've landed. When you beat a record, Bonzo announces it in a chat line only you can see and the trophy wall highlights the new trophy. Genuine, Monster and rarer catches can also trigger a RuneLite notification, so AFK fishers don't miss them.

It's all just for fun. The sizes exist only in the plugin, and nothing about your catch or your XP changes.

### Version 1 scope
- **Fish covered:** the standard catches that the game announces with a "You catch…" chat message, from shrimps to sharks, anglerfish and dark crabs (about 20 species). The exact list, and the exact message for each, are confirmed against the OSRS Wiki and the dev client during the build. Until then, this design assumes no particular wording.
- **Sizes:** pure luck. Each catch gets one random roll. The roll decides the tier, and then the size within that tier's slice of the species' range, so a higher tier is always a bigger fish. Fishing level, tools and location have no effect, so the plugin can't be mistaken for a real game mechanic.
- **Records per species:** biggest and smallest, each with date, tier and place caught.
- **Celebrations,** each one on/off in config: Bonzo's chat line on a new record, the tier name in that line and on the trophy wall, the panel highlight, and a RuneLite notification for Genuine, Monster and rarer catches.
- **Units:** pounds and ounces, or kilograms (config).

### Tiers
The odds are anchored to the game's own landmarks for rarity (the real big fish, and Heron, the Fishing pet), so that each named tier feels special in RuneScape terms and someone who fishes for years still finds something new.

| Tier | Chance per catch | Next to this game landmark |
|---|---|---|
| Ordinary | most catches | |
| Keeper | 1 in 1,024 | about as rare as a big bass |
| Specimen | 1 in 2,500 | as rare as a big swordfish |
| Genuine | the game's own rate | only the game's real big fish (see below) |
| Monster | 1 in 50,000 | the same league as Heron ([about 1 in 80,000 at sharks](https://oldschool.runescape.wiki/w/Heron)) |
| Legend | 1 in 1,000,000 | rarer than Heron for almost every kind of fish |
| Tall Tale | 1 in 20,000,000 | 200m Fishing XP is roughly two million catches: about a 1 in 10 lifetime chance |

Species with no real big fish skip the Genuine tier.

### The game's own big fish
The game already has real trophy fish. According to the OSRS Wiki ([Big bass](https://oldschool.runescape.wiki/w/Big_bass), [Big swordfish](https://oldschool.runescape.wiki/w/Big_swordfish), [Big shark](https://oldschool.runescape.wiki/w/Big_shark)), it gives a big bass for about every 1,000 bass caught, a big swordfish for every 2,500 swordfish, and a big shark for every 5,000 sharks. The big fish replaces the normal one, and the game announces it: "You catch an enormous shark!" The taxidermist in Canifis can stuff it for mounting in a player-owned house's Skill Hall.

The plugin treats these as the real thing, never as one of its own rolls:
- **Genuine is a tier of its own,** between Specimen and Monster. The game sets its rate, not the plugin: a big fish is never rolled, only recognised from the game's "You catch an enormous…" message. Its size always falls above every Specimen and below every Monster, so the game's "enormous" fish beat every Keeper and Specimen, and only Monsters, Legends and Tall Tales outgrow them.
- **Rarity order for bass.** A big bass (1 in 1,000) is slightly more common than Keeper and Specimen catches, though it always outweighs them. The trophy wall ranks by size, not rarity, and the game sets that rate, so we leave it as it is.
- **The trophy wall has a "Mounted" shelf** for them: the date and place of your first one, how many you've caught, and how many of that species you've caught since your last one. Counts start when the plugin is installed; it doesn't guess at catches from before.
- **Bonzo always reacts,** whatever the record settings: "A real whopper! Get it to the taxidermist in Canifis before it shrinks!" It also gets the full record celebration, plus a notification if those are switched on.
- **Two at once** (Rada's blessing, spirit flakes): each fish is its own entry.
- **No odds and no prediction.** The plugin never shows the chance of a big fish or how "due" you are. That's what [Big Fish Probability](https://github.com/sepcol/big-fish-probability) does, and a dry-streak meter is the opposite of a good fishing story.
- **Other trophy fish** (big harpoonfish, giant blue krill, golden haddock, orangefin, huge halibut, purplefin, swift marlin, golden tench) come from methods outside version 1. They join the Mounted shelf when their method does.

### The trophy wall panel
The trophy wall lives in RuneLite's side panel, opened from its own button in the sidebar. The side panel is 225 pixels wide and never scrolls sideways (`PluginPanel.PANEL_WIDTH`), so everything stacks top to bottom. It's built only from RuneLite's standard parts: `PluginPanel`, `MaterialTabGroup` for the tabs, `ItemManager.getImage` for fish icons, and `ColorScheme` colours, so it looks at home next to other plugins.

**The Trophy wall tab** (the default):

```
+--------------------------------+
| BONZO'S TROPHY WALL            |
| "Every fish has a story. Most  |
|  of them are short."           |
+----------------+---------------+
| [Trophy wall]  | Mounted shelf |
+----------------+---------------+
| Sort by: Fishing level     [v] |
|                                |
| [shark] Shark      1,302 caught|
|   Biggest   412 lb 7 oz        |
|             MONSTER  NEW!      |
|             3 Apr, Catherby    |
|   Smallest  61 lb 2 oz         |
|   Keeper 2 . Specimen 1        |
|   Genuine 2 . Monster 1        |
|                                |
| [lobs.] Lobster      844 caught|
|   Biggest   6 lb 11 oz         |
|             KEEPER             |
|   ...                          |
|                                |
| [crab]  Dark crab              |
|   Not yet caught               |
+--------------------------------+
|        [ Reset trophy wall ]   |
+--------------------------------+
```

**The Mounted shelf tab:**

```
+--------------------------------+
| [Trophy wall]  [Mounted shelf] |
+--------------------------------+
| [b.shark] Big shark            |
|   Landed 2                     |
|   First   9 Mar, Fishing Guild |
|   Sharks since your last: 1,204|
|                                |
| [b.sword] Big swordfish        |
|   Still out there...           |
|                                |
| [b.bass]  Big bass             |
|   Landed 5                     |
|   First   2 Feb, Catherby      |
|   Bass since your last: 311    |
+--------------------------------+
```

How it behaves:
- **Header:** the plugin's name and one of Bonzo's lines, a new one each time the panel opens.
- **Species cards:** one per species, with its item icon, catches so far, biggest and smallest catch (weight, tier, date, fishing area) and how many of each tier. Tiers with no catches are left out, so a card only grows as you earn it.
- **Tier labels** are coloured text, from plain white for Keeper up to a gold Tall Tale. The tier is always written out as a word, so the colour is never the only signal.
- **NEW!** marks a record set since you last opened the panel, and clears once you've seen it.
- **Species not yet caught** stay on the list, greyed out, so the trophy wall shows what's left to catch.
- **Sort by:** Fishing level (the default), most recent record, or best tier.
- **Mounted shelf:** one plaque per big fish, with the count, the first one's date and place, and the species' catches since your last one. Big fish you haven't caught show "Still out there...".
- **Reset trophy wall:** clears this account's records after a confirmation prompt. It's the only button that changes anything.
- **Empty panel** (nothing caught yet): Bonzo nudges you to go and catch something.

The exact colours, sizes and wording are settled during the build, against the dev client.

### Planned for later (not in version 1)
- **Bonzo's weekly contest:** a featured species and target weight each week, computed from the date alone, so every player sees the same contest with no server and no network.
- **Rare traits:** cosmetic variants (albino, scarred, golden) with a collection grid per species.
- **Named legends:** one famous individual per species, catchable once per account.
- **More catches:** barbarian, aerial and sailing fishing, minnows, karambwans, Tempoross and others with different or missing messages.

## 2. Prior art: does this already exist?
Searched on 2026-12-10:
- [x] Plugin Hub listing: https://runelite.net/plugin-hub. The listing is sorted by installs; its search box didn't filter without JavaScript, so the most-installed third (down to about 600 installs) was read in full. No plugin there gives caught fish a size or weight, keeps per-species record catches, or uses a trophy, contest, Bonzo or Hemenster theme.
- [x] Plugin Hub descriptor files: https://github.com/runelite/plugin-hub/tree/master/plugins. All 3,555 descriptor names were searched for `fish`, `angl`, `carp`, `catch`, `trophy`, `contest`, `record`, `size`, `weight`, `bonzo` and `hemenster`. For each of the 20 fishing-related matches, the `runelite-plugin.properties` description and tags at the pinned commit were read. None does this.
- [x] RuneLite's built-in plugins: https://github.com/runelite/runelite/tree/master/runelite-client/src/main/java/net/runelite/client/plugins. The `fishing` plugin covers spot overlays, minnows and session catch rates; no sizes or records.

| Existing plugin | Link to its source | What it does | Overlap with ours |
|---|---|---|---|
| Big Fish Probability | [sepcol/big-fish-probability](https://github.com/sepcol/big-fish-probability) | Tracks the odds of getting the real big bass, swordfish and shark | Both notice the big fish. It shows odds; we never do. We celebrate the catch and put it on the trophy wall, and size every other catch |
| Fishing (built-in) | [runelite/runelite: plugins/fishing](https://github.com/runelite/runelite/tree/master/runelite-client/src/main/java/net/runelite/client/plugins/fishing) | Spot overlays and session catch rate | Both count catches; no sizes, tiers or records |
| Fishing Counter Ultimate | [sleepywaffle96-maker/runelite-fishing-counter](https://github.com/sleepywaffle96-maker/runelite-fishing-counter) | Counts fish by type, with a "luck tracker" | Counting only; no sizes or records |
| Codex Annals | [Nubles/OSRS-Codex-Annals](https://github.com/Nubles/OSRS-Codex-Annals) | A lifetime timeline of account milestones | Celebrates milestones, not fish |

No existing plugin does this.

## 3. Jagex rules check
Against [docs/rules-reference.md](../rules-reference.md). Any "yes" stops the design.
- [ ] Does it predict or indicate a boss, raid or wave mechanic (attacks, projectiles, timing, where to stand)? **No.** It reacts only to a catch that has already happened. Tempoross, a Fishing boss, is out of scope.
- [ ] Does it tell the player which prayer to use, or count attacks, in combat? **No.**
- [ ] Does it add a menu entry that sends an action to the server, or change PvP attack options? **No.** It adds no menu entries at all.
- [ ] Does it unhide interface components, or move or resize click zones? **No.** It adds its own side panel and draws nothing over game interfaces.
- [ ] Does it give PvP information about other players (freezes, scouting, clan members)? **No.** It never looks at other players. Dark crabs are caught in the Wilderness, but the plugin only reads your own catch messages.
- [ ] Does it automate input or type into the chatbox? **No.** Bonzo's lines are local game messages added through RuneLite's `ChatMessageManager`; nothing is typed or sent, and no sent message is changed.
- [ ] Does it act like anything above, even if not named there? **No.** It gives no information that helps you fish, fight or move; the sizes are random and only describe the past.

## 4. RuneLite rejected-features check
- [ ] Is it on the rejected or not-considered list? **No, with one point for the reviewer.** The not-considered list includes "simulating content". We read that as faking game content, such as simulated raids or drops. This plugin adds a cosmetic number to real catches and never pretends something happened in the game. The design states it openly so the maintainer, and later Plugin Hub review, can judge.
- [ ] Does it depend on a paid external service? **No.** No network at all.
- [ ] Does it change core RuneLite UI or another plugin's settings? **No.** It adds its own side-panel button through `ClientToolbar`, the normal way for plugins, and touches no other settings.

## 5. Sensitive APIs it will need
| Entry | Reason |
|---|---|
| `net/runelite/client/config/ConfigManager.setRSProfileConfiguration` | Save this account's trophy records in our own config group, per account, so an alt's records don't overwrite the main's. |
| `net/runelite/client/config/ConfigManager.unsetRSProfileConfiguration` | Clear this account's records when the player chooses "Reset trophy wall". |

Nothing else. Chat lines (`ChatMessageManager`), notifications (`Notifier`) and the side panel (`ClientToolbar`) aren't on the sensitive list.

## 6. Data flows
- Network: none.
- Files: none (records go through `ConfigManager`). The records are small, for about 20 species in all:
  - per species: the biggest and smallest catch, a catch count, and a count per tier
  - per big fish: the first catch, a count, and the species' catch count at the last one
- Personal data shown, stored or logged: none. Records are tied to the account through RuneLite's own per-account profile; the plugin never reads the login name or account hash. Places are stored as a fishing area name from the plugin's own table, not as raw coordinates.

## 7. Coexistence with other plugins
- Config group: `silentframe-bonzos-trophy-wall`
- Events it consumes, menu entries it changes, input it listens to: none. It listens (without consuming) to `ChatMessage` events of the game-message type, and ignores every other plugin's `ConfigChanged` events through `ConfigGroups.isOwn`.
- Outside text: the game's catch message is only matched against our species table. The plugin shows only its own species names, never the game's text, so no outside text reaches the screen. If a later version ever shows outside text, it goes through `SafeText`.
- Client thread: catch handling is a table lookup and one random roll, so it never blocks. Saving records goes through `ConfigManager`, which writes in the background.
- What happens when it's turned off mid-game: `PluginLifecycle` removes everything, including the panel button, the event subscriptions and any pending notification.

## 8. Open questions
1. **Catch messages.** Do all standard catches announce themselves with a "You catch…" message, and does the plural form ("some shrimps") need special handling? The wiki already shows the wording varies: "You catch a raw bass." but "You catch a shark!". So every message is confirmed in the dev client before the species table is final.
2. **Multiple fish at once.** Some methods give two fish in one action. Does each fish get its own roll? Proposed: yes, one roll per fish the message names.
3. **Size ranges.** Real-world ranges suit real species; fantasy fish (lava eel, anglerfish, dark crab, sacred eel) need invented ones. Who signs off on the table: is a plausible range enough?
4. **Fishing area names.** A small bundled table of fishing spots by map region, with "Unknown waters" for the rest. Is that enough, or should version 1 skip the place altogether?
5. **"Simulating content."** Does the maintainer agree with the reading in section 4?
6. **Bonzo's voice.** Bonzo is written as a grizzled old sea dog. The game gives him no backstory, so ours is told only as his own boasts ("or so he tells anyone within earshot"), never as fact, and it can't be mistaken for game lore. Lines in his voice are an old fisherman's tall tales ("Nobody's going to believe you. I barely believe you."): original writing, not quotes from the game. Keep them short and few, so they don't become chat spam for players catching hundreds of fish an hour.
