---
name: plugin-idea
description: Turn a RuneLite plugin idea into a design doc in docs/designs/, checking first whether a plugin like it already exists and whether it follows Jagex's and RuneLite's rules. Use whenever someone proposes a new plugin or a big new feature, before any plugin code is written.
---

# Plugin idea → design doc

You're running the design gate for a plugin idea. The goal is a design doc in `docs/designs/<plugin-name>.md`, made from `docs/plugin-design-template.md`, and opened as a PR **with no plugin code**. Explain each step in plain words as you go: the person may be new to development.

## Steps
1. **Understand the idea.** Ask what the player would see and when it helps, until you can write section 1 of the template in a few sentences. Agree on a lowercase-kebab-case name. Section 1 opens with the player's hook (what they'll experience and why they'd want it), not a restatement of the request.

2. **Search for existing plugins before anything else.** Search all three sources and record the exact URLs:
   - https://runelite.net/plugin-hub: search the idea's key words and likely tags.
   - https://github.com/runelite/plugin-hub/tree/master/plugins: descriptor file names. For a likely match, open the descriptor file, follow its `repository=` link, and read that plugin's README.
   - https://github.com/runelite/runelite/tree/master/runelite-client/src/main/java/net/runelite/client/plugins: RuneLite's built-in plugins, which players already have.

   **If an existing plugin already does what the idea does, stop.** Tell the person which plugin, with the link to its source, and what overlaps. Suggest offering any missing feature to that plugin's author instead. Don't write a design for a duplicate.

3. **Check the rules.** Go through sections 3 and 4 of the template against `docs/rules-reference.md`. Re-read the Jagex guidelines page if the idea touches combat, bosses, PvP, menus or interfaces. **Any "yes" stops the design.** Say which rule and why, plainly. Treat "acts like" a forbidden feature as forbidden. Never suggest a workaround that keeps a forbidden effect.

4. **Sensitive APIs and data flows.** List which entries from `config/hub-rules/sensitive.txt` the plugin would need, and why. Prefer designs that need none. Network access needs its own ADR, so flag it.

5. **Coexistence.** Fill in section 7: own config group, no consumed events or changed menu entries unless essential, and everything undone when the plugin is turned off.

6. **Write and open it.**
   - Write `docs/designs/<plugin-name>.md` with Status "Proposed", on a branch `docs/design-<plugin-name>`.
   - **Keep this first PR at idea level:** what the plugin does, its rules and its data, so the reviewer decides only "should we build this, and is it allowed?". Leave section 9 (UI design) as the template has it. Do describe the facts about the UI that the rules check depends on: where it appears, whether it draws over the game, which buttons change anything, and when it writes to chat. Leave out sketches, mockups, colours, icons, styling and the exact wording of any lines a character speaks; they belong in step 7.
   - Run the check command (`.\tools\Invoke-Gradle.ps1 check`): the leak check covers docs too.
   - Open a PR whose description uses `.github/pull_request_template.md` plus two extra sections, in this order:
     1. **The pitch**, a new first section (see "Writing the pitch" below).
     2. The template's **In plain words**: what the PR adds, and every feature the pitch mentions, one plain line each, with no jokes. Define any term the pitch coins. Test: if the pitch were deleted, this section alone still describes the whole plugin.
     3. **Existing plugins and rules**, a new section: the search for existing plugins and the rules check, briefly, for the reviewer.
     4. The template's remaining sections.
   - Keep the pitch and In plain words about the plugin, as a player would meet it. Leave out:
     - how the idea was arrived at: research steps, rejected candidates, the original request
     - our own working rules: "never as fact", "our own writing, not a quote", "because the design gate comes first", or compliance lists of what the plugin doesn't touch. These belong in the design doc and in Existing plugins and rules, where the reviewer checks them.
   - **Check the layout** of the design doc and the PR description before publishing, and again after every edit:
     - a blank line before and after every table (without it, the next paragraph renders as an extra table row)
     - no tables or extra paragraphs nested inside list items; give them their own heading instead
     - notes about a table go under it as their own paragraph or section, never inside it
     - link text for long URLs in tables, so the columns stay readable
     - one idea per paragraph; split walls of text
   - **Save the pitch in the design doc before the PR merges.** Once the pitch is final, copy it word for word from the PR description into the doc as a "The pitch" section, just before section 1, and push that to the PR. A PR description isn't part of the repo, so without this the approved text lives only on the PR page. Its quoted lines are examples: the step 6 rule against a character's exact lines in the idea PR still holds, and step 7 settles the real ones in section 9.
   - Don't merge it. The maintainer approves designs.

7. **UI design, in a follow-up PR.** Only after the idea PR merges, and only if the plugin has a UI (a panel, an overlay, or lines a character speaks):
   - Fill in section 9 of the same design doc, on a branch `docs/design-<plugin-name>-ui`: sketches of each view, how it behaves, the look, the icon, and any character's lines in full.
   - Follow the art rule in `CLAUDE.md`: no AI-generated art except the pixel-art sidebar icon. Build the look from the game's own images and RuneLite's standard UI.
   - Same check command, same PR template and the same layout check. The pitch isn't repeated; In plain words says what the UI adds.
   - A mockup may help the review. Link it only if the reviewer can open it.
   - Plugin code waits until this PR merges too.

## Writing the pitch
The pitch sells the plugin to a player. It should be fun to read and impossible to misunderstand. **Clarity wins** whenever it conflicts with flavour.

- **Take the tone from official Old School RuneScape news posts** (https://secure.runescape.com/m=news/archive?oldschool=1):
  - a bold one-line summary, then an italic teaser line
  - plain feature headings
  - the player's problem or wish first, then what changes
  - "you" for the player, contractions, British spelling
  - short punchy lines mixed with longer ones
  - lore and in-world flavour, such as an NPC's voice where the plugin has one
  - exact figures ("1 in 5,000")
  - future work as "on our radar", never promised
- **Show, don't summarise.** Describe the moment the player sees, with a concrete example, instead of an adjective ("a 2 lb 3 oz trout", not "fun sizes"). Never restate the request back ("adds whimsy", "solves a common request").
- **Vary the rhythm; never sound algorithmic.** Mix sentence lengths and shapes, and vary the tone between sections. Before publishing, reread for repeated patterns and break them up: the same opener ("Every…" three times), stacked question-then-answer beats ("That trout? A 2 lb…"), or matched pairs ("same fish, same XP"). Use each device at most once.
- **Let jokes land softly.** A gentle, believable aside beats a blunt punchline. "A rocking chair, and nobody left to listen to his stories" works; following it with "He hated every minute of it." jars.
- **Every sentence should sound natural read aloud,** in the pitch and in "In plain words" alike. Reread line by line and fix any that sound written rather than said: a "this time" with no earlier time, a line that repeats the headline or another quote, two unrelated events joined by "and", a joke whose logic doesn't hold, or a grand phrase where a plain one would do. A playful mixed metaphor is fine, even welcome ("his sea legs have settled for the Fishing Guild"): it sounds like a person talking.
- **Say plainly that it's just for fun,** in a line or two: what changes in the game (ideally nothing) and whether anything leaves the player's PC. A short reassurance, not a checklist.
- **Stay inside the game's world.** Jokes, comparisons and images come from Gielinor and the player's time in it (fishing spots, banks, quests, NPCs), never from real-world films, TV, games or brands. A real-world reference breaks the spell, and it dates the pitch.
- **Borrow the tone, not the identity.** No Mod names, no Jagex team sign-off, nothing that reads as an official Jagex announcement.
- **Check every game fact** (names, places, drop rates, quest details) against the OSRS Wiki before using it. Invented flavour must read as playful, never as lore. When giving a real NPC a backstory the game doesn't have, tell it as the character's own claims ("or so he tells anyone within earshot").

## Never
- Write plugin code, or run `newPlugin`, before the design PRs are merged: the idea PR, and the UI design PR if the plugin has a UI.
- Soften a rules finding to let the idea through.
- Put personal details, paths or emails in the design doc.
- Write a pitch that could be mistaken for an announcement from Jagex or RuneLite.
