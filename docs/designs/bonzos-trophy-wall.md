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
The trophy wall lives in RuneLite's side panel, opened from its own button in the sidebar: a fish hanging from a hook, so it can't be mistaken for the Hiscores plugin's trophy. The side panel is 225 pixels wide and never scrolls sideways (`PluginPanel.PANEL_WIDTH`), so everything stacks top to bottom. It's built from RuneLite's standard parts: `PluginPanel`, `MaterialTabGroup` for the tabs, `ItemManager.getImage` for fish icons, and `ColorScheme` colours, so it looks at home next to other plugins. The sketches below aren't to scale.

**The Trophy wall tab** (the default):

```
+--------------------------------------+
| (hook) Bonzo's Trophy Wall           |
| .................................... |
| :              Bonzo               : |
| :  "Patience is just waiting with  : |
| :       a rod in your hand."       : |
| :..................................: |
| 7 of 9 species . best: Monster       |
| shark . 4 Genuine                    |
+------------------+-------------------+
|  [Trophy wall]   | Mounted shelf     |
+------------------+-------------------+
| Sort by  [ Fishing level        v ]  |
|                                      |
| v Standard fishing            7 of 9 |
| [shark] Shark             New record |
|         1,302 caught                 |
| Biggest        3 Apr . Fishing Guild |
| 412 lb 7 oz                  Monster |
| Smallest                  61 lb 2 oz |
| Keeper    2  Specimen 1  Genuine 2   |
| Monster   1  Legend   0  Tall Tale 0 |
|                                      |
| [lobster] Lobster                    |
|           844 caught                 |
| ...                                  |
|                                      |
| [crab] Dark crab                     |
|        Fishing level 85              |
|                                      |
|       ( Reset trophy wall )          |
+--------------------------------------+
```

**The Mounted shelf tab:**

```
+--------------------------------------+
|   Trophy wall    | [Mounted shelf]   |
+------------------+-------------------+
| Standard fishing       2 of 3 landed |
| +----------------------------------+ |
| | ( big  )  [ Big bass ]           | |
| | ( bass )  Genuine x2             | |
| |           First on 2 Feb         | |
| +----------------------------------+ |
| 311 bass caught since your last      |
|                                      |
| +----------------------------------+ |
| | ( big  )  [ Big swordfish ]      | |
| | ( sword)  Still out there...     | |
| +----------------------------------+ |
|                                      |
| ...                                  |
+--------------------------------------+
```

How it behaves:
- **Header:** the plugin's name, one of Bonzo's lines (see "Bonzo's lines" below), and a one-line summary: species caught, your best tier, and how many Genuine big fish you've landed.
- **Sections by fishing activity.** Fish are grouped by the activity that catches them, each under a heading you can fold shut, with a count of the species you've caught in it. Version 1 has one section, Standard fishing. A later activity, such as Aerial fishing, adds its fish to the plugin's species table under a new section name, and both tabs pick it up with no layout changes. An activity with no real big fish simply has no section on the Mounted shelf.
- **Species cards:** one per species, with its item icon, catches so far and a **New record** badge when it has one. Below that, each value sits on a line with its label:
  - **Biggest:** the date and fishing area, then the weight in large type, with its tier beside it.
  - **Smallest:** the weight.
  - **The tier ladder:** how many of each tier you've caught, with every tier always in the same place, so cards are easy to compare. Tiers you haven't caught yet stay dimmed, showing what's left to chase. Species with no real big fish leave Genuine out.
- **Tier colours** run from plain white for Keeper up to a gold Tall Tale. The tier is always written out as a word, so the colour is never the only signal. The frame around a species' icon takes the colour of its best tier.
- **New record** marks a record set since you last opened the panel, and clears once you've seen it.
- **Species not yet caught** stay on the list as a greyed-out outline with the Fishing level they need, so the trophy wall shows what's left to catch.
- **Sort by:** Fishing level (the default), most recent record, or best tier. Sorting works within each section.
- **Mounted shelf:** one wooden plaque per big fish: the fish on an oval mount, a brass nameplate, the count and the date of the first one, with your catches of that species since your last one underneath. Big fish you haven't caught show as a dark outline with "Still out there...".
- **Reset trophy wall:** at the end of the Trophy wall list, not fixed on screen, because a button that wipes everything shouldn't always be in view. It asks for confirmation inside the panel ("Clear it" or "Keep it") and is the only button that changes anything.
- **Empty panel** (nothing caught yet): every species shows as an outline, and Bonzo's lines come from a small set for new anglers.

The look borrows from the game itself without copying its art:
- **Bonzo's line** sits in a box styled like the game's chatbox: a tan parchment background in a dark brown frame, his name in the dark red the game uses for NPC names, and his words centred in black, inside quotation marks.
- **The plaques** are wooden boards with bevelled edges, lighter at the top and left and darker at the bottom and right, like the game's interface. The mount behind each fish is bevelled the other way, so it looks set into the wood.
- **The wood and parchment textures** are small pixel images we draw ourselves, shipped with the plugin. The fish icons come from the game client at runtime through `ItemManager`, so the plugin bundles no Jagex art.

The exact colours, sizes and wording are settled during the build, against the dev client.

### Bonzo's lines
Bonzo speaks in two places:
- **In the panel header:** a new line each time the panel opens. Switching tabs, sorting or folding a section keeps the same line, so he never chatters while you browse.
- **In chat, on a new record:** a line for the record's tier, like "A real whopper! Get it to the taxidermist in Canifis before it shrinks!" for a Genuine big fish. Ordinary catches get no chat line, so players catching hundreds of fish an hour see no chat spam.

The panel lines are drawn in a shuffled order, and none repeats until every line has been used. The order lives in memory only: after the client restarts, a new shuffle starts. The pool mixes three kinds of line:

**General lines** fit any player:

1. Every fish has a story. Most of them are short.
2. Forty years at sea, and the shrimp never got any bigger.
3. Mind your fingers. The Duke had cousins.
4. Nobody believes a fisherman. That's why I keep the scales.
5. Back in my day we weighed fish with a bucket and an honest face. I had the bucket.
6. A calm sea never made a good story.
7. The Karamja gale took my boots, my hat and my best harpoon. Never did find the boots.
8. Wet boots, full net. That's a good day.
9. I don't round up. The fish do that on their own, given time.
10. The Catherby gulls know my name. They don't say it kindly.
11. Ever seen a shark smile? I have. Didn't care for it.
12. Patience is just waiting with a rod in your hand.
13. The scales don't lie. I might. The scales don't.
14. I'd tell you about the one that got away, but it's still getting away.
15. Salt in the beard, sand in the boots. Wouldn't have it any other way.
16. I judged a contest once where the winning entry was a boot. Big boot, mind.
17. They call it a rocking chair. I call it a crow's nest with no view.
18. Reel steady. Fish can smell panic.
19. The sea gives and the sea takes. Mostly it takes my lunch.
20. You'll know a Monster when you see one. It'll be looking back.
21. Never trust a fish that's too easy to catch.
22. Sharpen your harpoon, mind your feet, and never name the fish.
23. I named a fish once. We're still not speaking.
24. Some days the fish win. Don't tell them I said so.
25. Count your catch twice: once for the bank, once for the story.
26. Good knots, dry tinder, and somebody to tell. That's all an angler needs.
27. Every whopper starts out as a tiddler with ambition.
28. Steady hands, a patient heart and salty language. Two out of three will do.
29. Don't let the gulls see your catch. They talk.
30. Rain's the best fishing weather. The fish can't tell you're wet.
31. I've seen fish fly. Well. Jump. Very high, mind.
32. Hemenster was a fine contest, once the carp started biting.
33. A lobster once pinched my pipe. Smoked it, too, I'd wager.
34. The trick to a big catch is a long line and a short memory.
35. Barnacles on the boat, stories in the bucket.
36. Old sea dogs don't retire. We just drift closer to the shore.
37. Fish don't care how many you've caught. Neither do I. Show me the big one.
38. Some anglers fish for supper. Some fish for glory. You look like a supper sort. For now.
39. There's a fish out there with your name on it. Fins crossed it's a big one.
40. I could tell you the secret to a Legend. But then you'd tell everyone, and where's the fun in that?

**Lines built from your records** keep the pool fresh even after every general line has been seen, because they change as the trophy wall grows. Each one joins the pool only when it fits. The words in angle brackets come from your records:

| Line | Joins the pool when |
|---|---|
| \<count\> \<species\> and counting. The sea's starting to notice you. | always, for your most-caught species |
| That \<weight\> \<species\>? I've told that one twice already. It's grown a pound each time. | your best record is Specimen or higher |
| A \<tier\> \<species\>! I've seen bigger. Once. I think. | you have a new record you haven't seen yet |
| No \<big fish\> yet? They're shy. Or clever. Probably clever. | a big fish is still missing from the Mounted shelf |
| \<count\> \<species\> since your last big one. Patience. Or a bigger hook. | you've landed at least one big fish |
| \<species\> still missing from the trophy wall. They've heard about you. | a species in the plugin is still uncaught |

**Lines for an empty trophy wall** replace the pool until the first catch:

1. Well? Those fish won't catch themselves.
2. An empty wall. I've seen emptier. Not many.
3. Grab a net. I'll grab the scales.
4. Every legend starts with a shrimp.

New lines can be added at any time, since each one is a single entry in the plugin's list.

### Planned for later (not in version 1)
- **Bonzo's weekly contest:** a featured species and target weight each week, computed from the date alone, so every player sees the same contest with no server and no network.
- **Rare traits:** cosmetic variants (albino, scarred, golden) with a collection grid per species.
- **Named legends:** one famous individual per species, catchable once per account.
- **More catches:** barbarian, aerial and sailing fishing, minnows, karambwans, Tempoross and others with different or missing messages. Each joins the trophy wall as its own section.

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
- Bonzo's line order: kept in memory only, never saved.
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
6. **Bonzo's voice.** Bonzo is written as a grizzled old sea dog. The game gives him no backstory, so ours is told only as his own boasts ("or so he tells anyone within earshot"), never as fact, and it can't be mistaken for game lore. Lines in his voice are an old fisherman's tall tales ("Nobody's going to believe you. I barely believe you."): original writing, not quotes from the game. The panel has many lines, so it stays fresh; chat gets a line only on a new record, so it never becomes spam. Are the 50 lines in "Bonzo's lines" the right voice, and is any one of them likely to be read as game lore?
