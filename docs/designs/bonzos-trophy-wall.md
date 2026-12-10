# Bonzo's Trophy Wall (`bonzos-trophy-wall`)

**Status:** Proposed
**Date:** 2026-12-10

## 1. What it does, for players
Fishing is one of the longest grinds in the game: a player with 200m Fishing XP has made roughly two million catches, and every shark looks the same as the last. Bonzo's Trophy Wall gives each catch a little story. In the Fishing Contest quest, Bonzo runs the contest at Hemenster and awards the Fishing trophy. In this plugin he never stopped judging: every fish you catch gets a size and weight, drawn by luck from a realistic range for its species. Most catches are ordinary; a few are Fine, Specimen, Monster or Legendary, and once in millions of catches comes a Mythic. A side panel is your trophy wall: your biggest (and smallest) catch of each species, with the date and the place you caught it, and how many of each tier you've landed. When you beat a record, Bonzo announces it in a chat line only you can see, the wall highlights the new trophy, and Legendary or better catches can trigger RuneLite's notification so AFK fishers don't miss them.

The sizes are flavour. They don't exist in the game, change nothing about the catch, and give no in-game reward.

### Version 1 scope
- **Fish covered:** the standard catches that the game announces with a "You catch…" chat message, from shrimps to sharks, anglerfish and dark crabs (about 20 species). The exact list and the exact message for each is confirmed against the OSRS Wiki and the dev client during the build; nothing here assumes a message format.
- **Sizes:** pure luck. Each catch rolls a percentile; the percentile picks the tier and, within the species' range, the size. Fishing level, tools and location have no effect, so the plugin can't be mistaken for a real game mechanic.
- **Tiers,** tuned so that long-term fishers still find something new:

  | Tier | About 1 in |
  |---|---|
  | Ordinary | (most catches) |
  | Fine | 20 |
  | Specimen | 500 |
  | Monster | 10,000 |
  | Legendary | 250,000 |
  | Mythic | 5,000,000 |

- **Records per species:** biggest and smallest, each with date, tier and place caught.
- **Celebrations,** each one on/off in config: Bonzo's chat line on a new record, the tier name in that line and on the wall, the panel highlight, and a RuneLite notification for Legendary and Mythic catches.
- **Units:** pounds and ounces, or kilograms (config).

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
| Big Fish Probability | https://github.com/sepcol/big-fish-probability | Tracks the odds of getting the real "Big bass/swordfish/shark" items | Name only: it tracks a real game drop, not sizes of ordinary catches |
| Fishing (built-in) | https://github.com/runelite/runelite/tree/master/runelite-client/src/main/java/net/runelite/client/plugins/fishing | Spot overlays and session catch rate | Both count catches; no sizes, tiers or records |
| Fishing Counter Ultimate | https://github.com/sleepywaffle96-maker/runelite-fishing-counter | Counts fish by type, with a "luck tracker" | Counting only; no sizes or records |
| Codex Annals | https://github.com/Nubles/OSRS-Codex-Annals | A lifetime timeline of account milestones | Celebrates milestones, not fish |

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
- Files: none (records go through `ConfigManager`). The records are small: two per species plus a count per tier, for about 20 species.
- Personal data shown, stored or logged: none. Records are tied to the account through RuneLite's own per-account profile; the plugin never reads the login name or account hash. Places are stored as a fishing area name from the plugin's own table, not as raw coordinates.

## 7. Coexistence with other plugins
- Config group: `silentframe-bonzos-trophy-wall`
- Events it consumes, menu entries it changes, input it listens to: none. It listens (without consuming) to `ChatMessage` events of the game-message type, and ignores every other plugin's `ConfigChanged` events through `ConfigGroups.isOwn`.
- Outside text: the game's catch message is only matched against our species table; the plugin never shows game text back to the player, only its own species names, so no outside text reaches the screen. Any text still shown from outside goes through `SafeText`.
- Client thread: catch handling is a table lookup and one random roll, so it never blocks. Saving records goes through `ConfigManager`, which writes in the background.
- What happens when it's turned off mid-game: everything removed by `PluginLifecycle`: the panel button, the event subscriptions and any pending notification.

## 8. Open questions
1. **Catch messages.** Do all standard catches announce themselves with a "You catch…" message, and does the plural form ("some shrimps") need special handling? To confirm in the dev client before the species table is final.
2. **Multiple fish at once.** Some methods give two fish in one action. Does each fish get its own roll? Proposed: yes, one roll per fish the message names.
3. **Size ranges.** Real-world ranges suit real species; fantasy fish (lava eel, anglerfish, dark crab, sacred eel) need invented ones. Who signs off on the table: is a plausible range enough?
4. **Fishing area names.** A small bundled table of fishing spots by map region, with "Unknown waters" for the rest. Is that enough, or should version 1 skip the place altogether?
5. **"Simulating content."** Does the maintainer agree with the reading in section 4?
6. **Bonzo's voice.** Lines in his voice ("Now THAT'S a fish!") are original writing, not quotes from the game. Keep them short and few, so they don't become chat spam for players catching hundreds of fish an hour.
