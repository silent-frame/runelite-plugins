# Bonzo's Trophy Wall (`bonzos-trophy-wall`)

**Status:** Approved
**Date:** 2026-12-10

## The pitch
The player-facing pitch approved with this design in [#2](https://github.com/silent-frame/runelite-plugins/pull/2), kept here word for word apart from two corrections: a Monster is "in the same league as" Heron rather than "about as rare", and Bonzo never tells you how "due" you are rather than "the odds", since the tier table lists them. It's the starting point for the plugin's README and Plugin Hub description. Its quotes and examples are illustrations: where it and the numbered sections differ, the numbered sections are the design, and the README takes its details from them.

**Bonzo's back, and he's weighing every fish you catch.**

*Every angler has a tale about the one that got away. Bonzo has hundreds, and the fish grow a little with every telling.*

Remember Bonzo from the Fishing Contest? He took your 5 coins, watched you haul in a giant carp, and handed you the Fishing trophy.

Before he judged contests, Bonzo spent forty years at sea, or so he tells anyone within earshot. He's hauled nets off Karamja in a gale and wrestled a shark twice the length of his boat. He'll also tell you he lost two fingers to a lobster he still calls "the Duke", though if you ask to see the hand, he changes the subject.

These days his sea legs have settled for the Fishing Guild, a rocking chair, and nobody left to listen to his stories.

That's about to change. He's dusted off his old scales, and nothing you catch escapes them. Your first trout might be a respectable 2 lb 3 oz. The next could barely tip the scales. Most catches are perfectly ordinary, the way fish tend to be.

Once in a while, though, something special bites, and Bonzo will be right there to see it.

> *"Wait till they hear about this one down the pub!"*

### From keeper to tall tale

| Tier | Chance per catch | Bonzo says… |
|---|---|---|
| Keeper | 1 in 1,024 | *"That's a keeper, that is."* |
| Specimen | 1 in 2,500 | *"Now THAT'S a Specimen!"* |
| Genuine | the game's own odds | *"A real whopper! Get it stuffed before it shrinks!"* |
| Monster | 1 in 50,000 | *"Somebody fetch a bigger net. And a witness."* |
| Legend | 1 in 1,000,000 | *"Saw one like that off Karamja once. Nobody believed me either."* |
| Tall Tale | 1 in 20,000,000 | *"Nobody's going to believe you. I barely believe you."* |

### How rare is rare?
A Monster is in the same league as Heron, Fishing's own pet. A Legend is rarer than Heron for almost every kind of fish. A Tall Tale is rarer still: even a player with 200m Fishing XP, roughly two million catches, has only about a 1 in 10 chance of ever landing one.

### The trophy wall
Each species gets its own spot on your trophy wall: your biggest catch, its weight and tier, and exactly when and where you caught it. Proof, at last.

Your smallest catch goes up too. A 1 oz shrimp makes a fine cautionary tale.

Beat your biggest catch and Bonzo will tell you all about it, at length. He knows your type.. eyes half shut, line in the water. If a Monster bites while you're not looking, RuneLite will give you a nudge, so it doesn't slip into the bank with the rest of your catch unnoticed.

### The genuine article
The game has a few whoppers of its own: the big bass, the big swordfish and the big shark. Examine a big bass and you'll read *"Whopper! I should get this stuffed!"* The big shark's verdict is blunter: *"It's a monster!"*

These real catches get their own tier, **Genuine**, and a place on the Mounted shelf. A Genuine fish always outweighs a Specimen. The shelf also remembers when you landed your first, and how many catches it's been since your last.

Bigger still are the Monsters, Legends and Tall Tales, fish that usually exist only in stories. Here, they make it onto the trophy wall.

Bonzo will never tell you how "due" you are. A good fishing story needs a surprise.

### Just for fun
Nothing here changes the game. You catch the same fish and earn the same XP, and the plugin sends nothing anywhere. The trophy wall is yours alone, and each of your accounts gets its own.

### On our radar
Bonzo has plenty more tales up his sleeve. A weekly contest, rare albino and golden catches, and a named legend for every species are all on our radar for later, though none of them are in the first version.

## 1. What it does, for players
Every angler has a tale about the one that got away, and the fish gets bigger every time it's told. Bonzo's Trophy Wall gives those tales a witness.

In the Fishing Contest quest, Bonzo judges the contest: he takes your entry fee and hands over the Fishing trophy for a giant carp. In this plugin, the grizzled old sea dog never stopped judging. Every fish you catch comes off the hook with its own size and weight, drawn by luck from a realistic range for its species.

Most catches are ordinary. A rare few turn out to be Keepers or Specimens. The game's own big fish count as Genuine. Rarer and bigger still are the Monsters, Legends and Tall Tales, fish that outgrow even the game's "enormous" ones.

A side panel is your trophy wall: your biggest and smallest catch of each species, with the date and the place you caught it, and how many of each tier you've landed. When you land a new biggest catch of Keeper tier or better, Bonzo announces it in a chat line only you can see, and the trophy wall highlights the new trophy. Genuine, Monster and rarer catches can also trigger a RuneLite notification, so AFK fishers don't miss them.

It's all just for fun. The sizes exist only in the plugin, and nothing about your catch or your XP changes.

### Version 1 scope
- **Fish covered:** the standard catches that the game announces with a "You catch…" chat message, from shrimps to sharks, anglerfish and dark crabs (about 20 species). The exact list, and the exact message for each, will be confirmed against the OSRS Wiki and the dev client during the build. Until then, this design depends on only one wording: the "You catch an enormous…" message for the game's big fish (open question 1).
- **Sizes:** pure luck. Each catch gets one random roll. The roll decides the tier, and then the size within that tier's slice of the species' range, so a higher tier is always a bigger fish. Fishing level, tools and location have no effect, so the plugin can't be mistaken for a real game mechanic.
- **Records per species:** biggest and smallest, each with date, tier and place caught. Only a new biggest catch of Keeper tier or better is celebrated. A species' first catch and new smallest catches update the trophy wall quietly, because both come often early on: a new player's first catch of every species would otherwise set off a chat line.
- **A big fish** counts as one catch of its species, at Genuine tier, so it adds to that species' catch total and can be its biggest record.
- **Celebrations,** each one on/off in config: Bonzo's chat line on a celebrated record, his chat line for a Genuine big fish (a separate switch, on by default), the tier name in his lines and on the trophy wall, the panel highlight, and a RuneLite notification for every Genuine, Monster and rarer catch, whether or not it's a record.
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
- **Rarity order for bass.** A big bass (1 in 1,000) is slightly more common than a Keeper (1 in 1,024) and 2.5 times as common as a Specimen (1 in 2,500), though it always outweighs them. The trophy wall ranks by size, not rarity, and the game sets that rate, so we leave it as it is.
- **The trophy wall has a "Mounted" shelf** for them: the date and place of your first one, how many you've caught, and how many of that species you've caught since your last one. Counts start when the plugin is installed and run only while it's switched on; it doesn't guess at catches it didn't see.
- **Bonzo reacts in chat to every big fish,** even when it isn't a record: "A real whopper! Get it to the taxidermist in Canifis before it shrinks!" This line has its own switch, on by default, separate from the record chat line. A big fish that is also a record gets the rest of the record celebration too. Like every Genuine catch, it sends a notification if notifications are switched on.
- **Two at once** (Rada's blessing, spirit flakes): proposed as one entry per fish, but open question 2 confirms what message the extra fish produces and whether it can be a big fish.
- **No odds and no prediction.** The plugin never shows the chance of a big fish or how "due" you are; that's what [Big Fish Probability](https://github.com/sepcol/big-fish-probability) does. The Mounted shelf's count of catches since your last big fish is a plain tally of what already happened, with no odds or expected wait beside it.
- **Other trophy fish** (big harpoonfish, giant blue krill, golden haddock, orangefin, huge halibut, purplefin, swift marlin, golden tench) come from methods outside version 1. They join the Mounted shelf when their method does.

### The trophy wall panel
The trophy wall lives in RuneLite's side panel, opened from its own sidebar button. It draws nothing over the game, adds no menu entries, and its only button that changes anything is "Reset trophy wall", which asks for confirmation first and clears both tabs for the current account: the saved records and any batch not yet saved, so nothing old is written back. It's disabled at the login screen, where there's no account to clear. It has two tabs:
- **Trophy wall:** a card for each species with its records and how many of each tier you've caught. Species you haven't caught yet stay on the list, greyed out. Cards sort by Fishing level, most recent record or best tier. Fish are grouped by fishing activity, so a later activity joins as a new section without a redesign.
- **Mounted shelf:** one entry per big fish, as described above.

Bonzo speaks in two places:
- **At the top of the panel,** a new line each time the panel opens. Switching tabs or sorting keeps the same line.
- **In chat,** only on a celebrated record (a new biggest catch of Keeper tier or better) or a Genuine big fish. Other catches get no chat line, so players catching hundreds of fish an hour see no chat spam.

The panel's look and Bonzo's lines are designed in section 9, added in a follow-up PR once this idea is approved.

### Planned for later (not in version 1)
- **Bonzo's weekly contest:** a featured species and target weight each week, computed from the date alone, so every player sees the same contest with no server and no network.
- **Rare traits:** cosmetic variants (albino, scarred, golden) with a collection grid per species.
- **Named legends:** one famous individual per species, catchable once per account.
- **More catches:** barbarian, aerial and sailing fishing, minnows, karambwans, Tempoross and others with different or missing messages. Each joins the trophy wall as its own section.

## 2. Existing plugins: does this already exist?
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
- [ ] Does it automate input or type into the chatbox? **No.** Bonzo's lines are local game messages added through RuneLite's `ChatMessageManager`; nothing is typed or sent, and no sent message is changed. Each line starts with the plugin's name in its own colour ("[Trophy Wall] Bonzo: …"), so it can't be mistaken for the game's own text or real NPC speech.
- [ ] Does it act like anything above, even if not named there? **No.** It gives no information that helps you fish, fight or move; the sizes are random and only describe the past.

## 4. RuneLite rejected-features check
- [ ] Is it on the rejected or not-considered list? **No, with one point for the reviewer.** The not-considered list includes "simulating content". We read that as faking game content, such as simulated raids or drops. This plugin adds a cosmetic number to real catches and never pretends something happened in the game. The design states it openly so the maintainer, and later Plugin Hub review, can judge.
- [ ] Does it depend on a paid external service? **No.** The plugin makes no network calls.
- [ ] Does it change core RuneLite UI or another plugin's settings? **No.** It adds its own side-panel button through `ClientToolbar`, the normal way for plugins, and touches no other settings.

## 5. Sensitive APIs it will need
| Entry | Reason |
|---|---|
| `net/runelite/client/config/ConfigManager.setRSProfileConfiguration` | Save this account's trophy records in our own config group, per account, so an alt's records don't overwrite the main's. |
| `net/runelite/client/config/ConfigManager.unsetRSProfileConfiguration` | Clear this account's records when the player chooses "Reset trophy wall". |

Nothing else. Chat lines (`ChatMessageManager`), notifications (`Notifier`) and the side panel (`ClientToolbar`) aren't on the sensitive list.

## 6. Data flows
- Network: none from the plugin. RuneLite itself uploads config to its own servers when a player is logged into a RuneLite account, so the records travel with the rest of that player's RuneLite settings. They hold only fish weights, dates, counts and area names.
- Files: none (records go through `ConfigManager`). The records are small, for about 20 species in all:
  - per species: the biggest and smallest catch, a catch count, and a count per tier
  - per big fish: the first catch, a count, and the species' catch count at the last one
- **How records are saved:** in batches, not on every catch: every few minutes, on logout, when the plugin is switched off, when the client closes, and before RuneLite switches to another account's profile (for example a hop to a Leagues world). Each pending batch belongs to the profile it was caught under, so it's never written into another. An AFK fisher catches a fish every few seconds, and each save could be uploaded. Only a client crash can lose counts: at most the last few minutes.
- **How records are laid out:** one config key per species, named by a fixed identifier that never changes with the display name, plus a version number from the first release, so a later version can convert old records without wiping anyone's trophy wall. This format is hard to change once players have records, so an ADR is planned to fix it before the build.
- **Game modes:** RuneLite already keeps a separate profile for Leagues, Deadman and beta worlds, so catches there don't mix with a main account's records.
- Kept in memory only, never saved: Bonzo's line order, and the "New record" badges. A badge marks a record set during this client session that you haven't yet seen in the panel; records set before a restart show without one.
- Personal data shown, stored or logged: none. Records are tied to the account through RuneLite's own per-account profile; the plugin never reads the login name or account hash. Places are stored as a fishing area name from the plugin's own table, not as raw coordinates.

## 7. Coexistence with other plugins
- Config group: `silentframe-bonzos-trophy-wall`
- Events it consumes, menu entries it changes, input it listens to: none. It listens (without consuming) to `ChatMessage` events of the type the catch messages really use: RuneLite's built-in fishing plugin reads them as `SPAM`, the filterable type, and the "enormous" messages will be confirmed in the dev client (open question 1). It ignores every other plugin's `ConfigChanged` events through `ConfigGroups.isOwn`.
- Outside text: the game's catch message is only matched against our species table. The plugin shows only its own species names, never the game's text, so no outside text reaches the screen. If a later version ever shows outside text, it goes through `SafeText`.
- Client thread: catch handling is a table lookup and one random roll, so it never blocks. Records are saved in batches through `ConfigManager`, which writes in the background.
- What happens when it's turned off mid-game: RuneLite removes the plugin's own event subscriptions itself, and `PluginLifecycle` removes everything the plugin registers by hand, including the panel button.

## 8. Open questions
1. **Catch messages.** Do all standard catches announce themselves with a "You catch…" message, and does the plural form ("some shrimps") need special handling? The wiki already shows the wording varies: "You catch a raw bass." but "You catch a shark!". So every message will be confirmed in the dev client before the species table is final, including the "enormous" ones the Genuine tier depends on, and which chat message type each arrives as.
2. **Multiple fish at once.** Some methods give two fish in one action. Does each fish get its own roll? Proposed: yes, one roll per fish. Rada's blessing and spirit flakes may announce the extra fish with a message that doesn't start with "You catch…", so their messages, and whether the extra fish can be a big fish, are checked in the dev client.
3. **Size ranges.** Real-world ranges suit real species; fantasy fish (lava eel, anglerfish, dark crab, sacred eel) need invented ones. Who signs off on the table: is a plausible range enough?
4. **Fishing area names.** A small bundled table of fishing spots by map region, with "Unknown waters" for the rest. Is that enough, or should version 1 skip the place altogether?
5. **"Simulating content."** Does the maintainer agree with the reading in section 4?
6. **Bonzo's voice.** Bonzo is written as a grizzled old sea dog. The game gives him no backstory, so ours is told only as his own boasts ("or so he tells anyone within earshot"), never as fact, and it can't be mistaken for game lore. Lines in his voice are an old fisherman's tall tales ("Nobody's going to believe you. I barely believe you."): original writing, not quotes from the game. The panel has many lines, so it stays fresh; chat gets a line only on a celebrated record or a Genuine big fish, so it never becomes spam. The lines themselves are reviewed with the UI design in section 9.

## 9. UI design
Added in a follow-up PR once this design is approved, before any plugin code.
