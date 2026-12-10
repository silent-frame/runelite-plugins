# runelite-plugins: instructions for Claude Code

This repo is public. Two people work in it with Claude Code: a maintainer, and a contributor who is new to development. These instructions apply to every session, whoever started it. They stand alone: don't assume any other instructions exist.

## Who you're working with
- Explain **why**, not just what, in plain words. Say what each technical term does the first time you use it. The contributor is learning from every session.
- Before a choice that's hard to undo, explain the options and trade-offs and let the person choose.
- When something is unclear, ask. Don't guess at game rules.

## Hard rules
1. **Design gate first.** Write no plugin feature code until that plugin's design doc (`docs/designs/<name>.md`, from `docs/plugin-design-template.md`) has been approved in a merged PR, plus its UI design PR if the plugin has a UI. Use the `/plugin-idea` skill to write one.
2. **Never build anything that breaks Jagex's or RuneLite's rules** (`docs/rules-reference.md`). Never build:
   - input automation
   - actions sent to the game server for the player
   - boss, raid or wave mechanic prediction or indicators
   - prayer or where-to-stand guidance
   - PvP opponent information
   - anything that evades or probes Jagex's anti-cheat

   If a request leans that way, say so plainly and stop.
3. **Don't recreate existing plugins.** If the search for existing plugins finds one that does the same thing, report it with its exact link and stop.
4. **Never weaken a check to get a pass.** Don't do any of these:
   - edit `config/hub-rules/`, `config/leak-check/` or the build-logic checks
   - add a `sensitive-apis.txt` entry without a real reason
   - skip or delete tests
   - skip git hooks (`--no-verify`)

   Fix the cause, or ask.
5. **Never commit secrets or personal details.** That includes keys, tokens, passwords, emails other than GitHub noreply ones, drive paths, home folder paths, PC names and real names. Plans, scratch notes and session notes stay outside the repo, or in the git-ignored `.local/`. `verifyNoLeaks` checks this, but don't rely on it.
6. **Never merge PRs and never push to `main`.** Work on a branch named `<type>/<short-name>` (for example `feat/loot-notes`), open a PR, and let the other person review it.

## How plugins are built here
- Each plugin is in `plugins/<name>/`.
- New plugins come only from `.\tools\Invoke-Gradle.ps1 newPlugin --name=<name>`.
- Java 11 only. No libraries beyond what Plugin Hub's standard build provides.
- Shared code goes in `commons/`, never into a plugin's `commons` folder. Then run `syncCommons` ([ADR 0003](docs/decisions/0003-vendored-commons.md)).
- **Coexistence** ([docs/security-model.md](docs/security-model.md)):
  - Register everything through `PluginLifecycle`.
  - Store settings only in the plugin's own config group.
  - Ignore other plugins' config changes (`ConfigGroups.isOwn`).
  - Pass outside text through `SafeText`.
  - Never consume input or menu events that aren't ours.
  - Never block the client thread.
- Use the injected `OkHttpClient`, `Gson` and `ScheduledExecutorService`. Never create your own.
- **Art:** never generate art with AI. The one exception is the plugin's pixel-art sidebar icon, which must stay true to Old School RuneScape's style. Everything else a plugin shows uses the game's own images, loaded from the client while it runs (for example `ItemManager` and `SpriteManager`), or RuneLite's standard UI.

## Commands
- **Check command:** `.\tools\Invoke-Gradle.ps1 check`. Run it before every commit. If `tools/` changed, also run `Invoke-Pester -Path tools\tests`.
- **Try a plugin:** `.\tools\Invoke-Gradle.ps1 :plugins:<name>:run`.
- Every new Gradle command runs through `tools\Invoke-Gradle.ps1`, which uses the portable JDK in `.toolchain\`.

## Commits and PRs
- PR titles and commit messages follow `CONTRIBUTING.md`, "Commit messages and PR titles": `type(scope): summary`, at most 72 characters, no emoji. The PR title matters most, because the squash merge makes it the commit on `main`.
- PR descriptions use `.github/pull_request_template.md`. Fill in "In plain words" and the rules checklist honestly.
- Changelogs (`plugins/<name>/CHANGELOG.md`) say what changed for players only. They are public, so no internal details.
- Code comments explain *why*, never repeat the code. Known shortcuts get a `shortcut: <limit>, <when to fix>` comment.
