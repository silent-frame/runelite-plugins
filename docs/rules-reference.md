# Rules reference

The external rules our plugins follow, with sources. When a source changes, update this page and the rule lists in `config/hub-rules/` in the same PR.

Last checked: 2026-12-09.

## Jagex: Third Party Client Guidelines (Old School)
Source: https://secure.runescape.com/m=news/third-party-client-guidelines?oldschool=1

- Only approved clients may be used; RuneLite is one.
- **Boss fights.** Covers all raids sub-bosses, Slayer bosses, demi-bosses and wave-based minigames, including the Fight Caves and Inferno. Not allowed:
  - next-attack prediction (timing or style)
  - projectile targets, target locations or impact locations
  - prayer-switching indicators
  - attack counters
  - anything that *automatically* shows where to stand or not stand (tiles the player marks by hand are fine)
- **Menus.** Not allowed:
  - adding menu entries that send actions to the server (except Max cape and achievement diary cape entries)
  - changing Attack-type options in PvP
  - changing blackjacking options
  - reordering or removing player options such as "Trade with"
- **Interfaces.** Not allowed:
  - unhiding components (for example the special attack bar, or the minimap in Barrows)
  - moving or resizing click zones of 3D components, combat options, inventory, worn equipment, spellbook or prayer book
- **Combat examples.** Not allowed:
  - showing when a boss mechanic starts or ends, or adding audio or visual cues for one (unless the player triggers them by hand)
  - telling the player which prayer to use in any combat situation
  - marking opposing clan members in PvP
  - helping you "flinch" an opponent
  - showing freeze timers, which player an NPC targets, PvP loot, or your opponent's opponent
  - extra information for scouting PvP targets
  - revealing the Sotetseg maze
- **Misc.** No world interaction in detached camera mode.
- **Catch-all:** "Any features which act similarly to those described in the above list can also be considered unacceptable."

## RuneLite: Rejected or Rolled Back Features
Source: https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features

- **Removed at Jagex's request:**
  - helpers for AoE, Zulrah, Volcanic Mine, Demonic Gorillas, Cerberus and the Fight Caves (Jad)
  - Barbarian Assault left-click calling
  - clicking through the inventory background
  - manipulating the client window (minimize, focus)
  - Hallowed Sepulchre trap prediction
- **Not considered (selection):**
  - resizing the spellbook
  - generic player highlighting
  - mouse keys
  - freeze timers, skull or PK warnings, level-based PvP indicators
  - new high-end PvM boss plugins
  - camera presets
  - party auto-rejoin
  - touchscreen or controller support
  - plugins built entirely on player-entered IDs
  - Twitch-style emotes
  - exposing or exporting player information, or crowdsourcing data about other players
  - simulating content
  - **autotyping**: inserting text into the chatbox, or changing messages after the player sends them
  - manipulating core RuneLite UI (overlays, info boxes, overlay anchors, sidebar, root frame)
  - modifying other plugins' configs
  - significantly altering game content or assets
  - standalone content unrelated to the game
  - adult content
  - **new plugins (from 2026-10-14) with significant features behind paid external services**
- **Menu swaps.** Conditional menu entry removal (by friend status or NPC type) can be overpowered. Left-click and shift-click swaps for NPCs are allowed under Jagex's guidelines.
- **Language and APIs:**
  - Java only.
  - Forbidden:
    - reflection, JNI/JNA, subprocesses, `Runtime`, `java.lang.management`
    - downloading or vendoring code at runtime
    - `HttpURLConnection`, `java.net.http`
    - creating our own `OkHttpClient` or `Gson`
    - `java.io` file APIs (use `Filepath`)
    - `Desktop.open` and `Desktop.browse`, `LinkBrowser.open` (`LinkBrowser.browse` is fine)
    - `Thread.interrupt`, `Thread.sleep`, `System.getenv`, `KeyboardFocusManager`, `Robot`
    - the `net.runelite` package
    - obfuscated code
  - Restricted: `Client.hopToWorld`, `Filepath.Unchecked`, `ScriptEventBuilder.setCanSendPackets`.
  - Sensitive: `Client.menuAction` (only the collection log search use is accepted) and `Client.runScript`.

## Plugin Hub: submission and review
Sources: https://github.com/runelite/plugin-hub (README), https://github.com/runelite/runelite/wiki/Plugin-Hub-Review and https://github.com/runelite/plugin-hub-tooling (packager source)

- **Submitting:** add `plugins/<name>` to the `runelite/plugin-hub` repo with `repository=<https clone URL ending .git>` and `commit=<40-character hash>`. Optional keys: `warning`, `disabled`, `unavailable`, `jarSizeLimitMiB`.
- **Required files:**
  - `runelite-plugin.properties` with `displayName`, `author`, `description`, `tags`, `plugins` and `build`
  - a README
  - a LICENSE (BSD 2-Clause is the norm)
  - `icon.png` is optional: at most 48×72 px and 256 KiB
- **Standard build:** the packager compiles `src/main/java`, `src/main/resources` and `lombok.config` only, with release 11. Its libraries are `net.runelite:client`, Lombok 1.18.30 and JetBrains annotations 23.0.0. Tests aren't built. Our pinned copy: `config/hub-standard-build/standard-build.gradle`.
- **Packager limits:**
  - jar at most 10 MiB
  - class files at Java 11 or older
  - Gradle files indented with tabs, at most 120 columns
  - no class files in resources
- **Review:**
  - Done by humans plus an automated review bot (since 2026-04), on submission and on every update.
  - It covers security and rule compliance, not whether the plugin works, its performance, or whether it breaks other plugins.
  - "If we cannot review every single line of source code that your plugin will execute, we will not accept it."
