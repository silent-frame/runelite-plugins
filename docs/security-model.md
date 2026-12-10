# Security model

What we protect, what could go wrong, and what stops it. Each control names what enforces it: a check that fails the build, a review step, or a habit.

## What we protect
1. **The player's account.** No ban risk from our features, and no access to their login.
2. **The player's PC.** Our plugins run inside their RuneLite client with the same rights as the client.
3. **Other plugins.** Players run ours alongside dozens of others in the same client. Plugin Hub reviewers don't check whether a plugin breaks other plugins, so that check is ours.
4. **This repo.** It's public. See [ADR 0007](decisions/0007-leak-prevention.md).

## Where each check runs
Every change passes four layers before it reaches players. Each layer assumes the one before it can be skipped or wrong: anyone can skip the check command on their own PC, so CI runs it again; checks can't judge a design, so a person reviews; and the two of us can be wrong together, so Plugin Hub reviewers look too.

```mermaid
flowchart LR
  pc["Our PCs<br/>check command: build, tests,<br/>API rules, leak check"] --> ci["CI on every PR<br/>the same checks, commit emails,<br/>PR title"]
  ci --> review["Review by the other person<br/>design doc, rules checklist,<br/>coexistence rules"]
  review --> hub["Plugin Hub reviewers<br/>RuneLite's people and review bot"]
  hub --> players["Players"]
```

## Threats and controls

### Rule-breaking features (ban risk)
- **Design gate.** Every plugin idea gets a design doc before any code ([plugin-design-template.md](plugin-design-template.md)). The doc covers:
  - a search for existing plugins, with exact sources
  - Jagex's Third Party Client Guidelines
  - RuneLite's rejected-features list
- **Never build:**
  - input automation of any kind
  - anything that sends actions to the game server for the player
  - prediction or indicators of boss, raid or wave mechanics
  - prayer or where-to-stand guidance in combat
  - PvP opponent information
- **Review.** The PR template's rules checklist; the reviewer reads the design doc.
- **Enforced by:** `/plugin-idea` (Claude Code skill), the design template, the PR template, two-person review.

### Forbidden or sensitive APIs
- `verifyHubRules` reads each compiled class's constant pool with the JDK's `javap`. The constant pool is the list of every class, method and field the compiled code uses. Each entry is matched against:
  - `config/hub-rules/disallowed.txt`: always fails. Examples: reflection, native code, starting programs, `java.io` file access, our own HTTP clients, `Thread.sleep`, `Robot`.
  - `config/hub-rules/sensitive.txt`: fails unless the plugin's `sensitive-apis.txt` lists it with a reason. Examples: `menuAction`, menu entry changes, input listeners, OkHttp, settings writes.
- Checking compiled code catches uses that a search of the source would miss (method references, fully qualified names).
- An entry in `sensitive-apis.txt` that nothing uses also fails, so the file stays accurate.
- **Enforced by:** `verifyHubRules` on commons and every plugin.

### Interfering with other plugins
| Rule | Why | Enforced by |
|---|---|---|
| Settings live in our own config group `silentframe-<plugin>` (a config group is the name RuneLite stores a plugin's settings under) | Two plugins sharing a group would overwrite each other's settings | `ConfigGroups` plus each plugin's config test |
| Ignore every other plugin's config changes: start `ConfigChanged` handlers with `ConfigGroups.isOwn(...)` | Our behavior must not depend on someone else's settings | Review |
| Never write another plugin's settings, or turn other plugins on or off | Plugin Hub rule; it breaks the other plugin | `verifyHubRules` (settings writes are sensitive; `PluginManager` is forbidden) |
| Everything set up in `startUp` is undone in `shutDown` | A leftover overlay or listener keeps running after the player turns our plugin off | `PluginLifecycle`; review |
| No static mutable state (fields shared across plugin restarts) | It survives `shutDown` and leaks between sessions | Review |
| Don't consume keyboard, mouse or menu events unless it's our own hotkey or entry | A consumed event never reaches the game or other plugins | `verifyHubRules` (consume is sensitive) |
| Don't reorder or remove other plugins' menu entries | Breaks their features, and can break Jagex's menu rules | `verifyHubRules` (menu changes are sensitive) |
| Never block the client thread (the thread that runs the game) or the client's shared scheduler | Freezes the game and every plugin | `Thread.sleep` forbidden, new threads sensitive; review |

### Chat-tag injection
- The game reads tags inside text: `<col=ff0000>` sets a color and `<img=1>` shows an icon. A player name, chat message or outside string containing tags could recolor our messages or make them look like system messages.
- All text the plugin didn't write itself passes through `SafeText.escapeTags` (or `stripTags`) before it's shown.
- **Enforced by:** `SafeText` and its tests; review.

### Data leaving the plugin
- No network access and no file access by default. Settings are stored through RuneLite's `ConfigManager`.
- No player names or account IDs in logs.
- Network access, if ever needed, requires all of the following:
  - its own ADR
  - the client's injected `OkHttpClient` (never our own)
  - HTTPS to listed hosts only
  - no player identifiers unless the player opted in
  - a `warning=` line in the plugin's Plugin Hub descriptor file
- **Enforced by:** `verifyHubRules` (OkHttp is sensitive; raw sockets and other HTTP clients are forbidden); design gate.

### A compromised or malicious library
- Plugins use only what Plugin Hub's standard build provides: the RuneLite client, Lombok and JetBrains annotations.
- Every downloaded file is checksum-pinned ([ADR 0004](decisions/0004-portable-toolchain.md)).
- `net.runelite` packages come only from RuneLite's repository.
- CI actions are pinned to commit SHAs.
- **Enforced by:** `verifyRuntimeDeps`, `verifyStandaloneBuild`, Gradle dependency verification, `settings.gradle`.

### Claude Code reaching secrets
- `.claude/settings.json` (shared by everyone who clones this repo) denies:
  - reading `.env` files, keys, `~/.ssh`, `~/.aws` and RuneLite's `credentials.properties`
  - pushing to `main`, skipping git hooks and merging PRs
- It defines no hooks, so cloning this repo never makes anyone's PC run our scripts automatically.

### The dev client's login token
- Logging a Jagex account in to the dev client writes `credentials.properties` into the `.runelite` folder in your user profile. That file is a session token in plain text: anyone holding it is logged in as you.
- Never copy, share or commit it. `.gitignore` and `.claude/settings.json` cover it.
- Delete it after a dev session. Prefer a separate test account for development.

### Leaks from this public repo
- See [ADR 0007](decisions/0007-leak-prevention.md).
- **Enforced by:** `verifyNoLeaks`, CI email check, GitHub push protection.

## Reporting a problem
See [SECURITY.md](../SECURITY.md).
