# Contributing

Thanks for your interest. This project is deliberately strict, because our plugins run in players' game clients next to many other plugins.

## Before you start
Every plugin goes through the same steps. Most ideas stop at the first one, and that's the point:

```mermaid
flowchart LR
  idea["Plugin idea"] --> gate["/plugin-idea:<br/>search for existing plugins,<br/>check the game rules"]
  gate -->|"already exists<br/>or breaks a rule"| stop["Stop"]
  gate -->|"new and allowed"| design["Design PR:<br/>a design doc in docs/designs"]
  design -->|"approved and merged"| ui["UI design PR:<br/>section 9 of the same doc<br/>for plugins with a UI"]
  design -->|"approved and merged,<br/>no UI"| build
  ui -->|"approved and merged"| build["Build PRs:<br/>code, tests, changelog"]
  build -->|"checks pass,<br/>reviewed, merged"| release["Release to Plugin Hub<br/>(docs/release.md)"]
```

- **New plugin ideas** start as a design doc, not code: copy [docs/plugin-design-template.md](docs/plugin-design-template.md) to `docs/designs/<name>.md` and open a PR with just that. A plugin with a UI then gets a second, smaller PR for its UI design.
  - We check whether a plugin like it already exists, and whether it follows Jagex's and RuneLite's rules ([docs/rules-reference.md](docs/rules-reference.md)).
  - We don't build plugins that already exist.
- **Fixes and small improvements:** open an issue first if the change is bigger than a few lines.

## Making a change
1. Set up: see "Getting started" in the [README](README.md).
2. Work on a branch named `<type>/<short-name>` (for example `fix/overlay-position`).
3. Run the check command before each commit: `.\tools\Invoke-Gradle.ps1 check`.
4. Open a PR and fill in the template. Every PR needs an approving review and passing checks before it merges.

## Commit messages and PR titles
PRs are squash-merged: each PR becomes one commit on `main`. Its **title** becomes the commit's subject line and its **description** becomes the commit's body. They're what `git log` shows for good, so they're written with care. Commits on your own branch can be rough, because they disappear in the squash.

**Title:** `type(scope): summary`, following [Conventional Commits](https://www.conventionalcommits.org/). CI checks the format (`.github/workflows/pr-title.yml`).

| Part | Rule |
|---|---|
| `type` | `feat` (something new for players), `fix` (a bug fix), `docs`, `test`, `refactor` (same behavior, better code), `build` (Gradle and tools), `ci`, `chore` (upkeep). Also `perf`, `style`, `revert`. |
| `(scope)` | What you touched: a plugin name (`loot-notes`), `commons`, `tools`, `ci` or `docs`. Leave it out only when the change covers the whole repo. |
| `!` | After the type or scope when the change breaks something for players or contributors, such as settings being reset: `feat(loot-notes)!: ...` |
| `summary` | Says what changed, so nobody has to open the PR to find out. Starts lowercase, reads as a command ("add", not "added"), no period at the end. The whole title stays within 72 characters. |

- Good: `fix(loot-notes): keep notes after logout`, `feat(commons): add a safe way to show player names`, `docs: explain the release steps`
- Not good: `Fix stuff`, `update`, `fix: Bug.` (they don't say what changed, or break the format)
- No emoji.

**Description:** fill in the PR template (`.github/pull_request_template.md`): what changed and why in plain words, and how you checked it.

## Rules the checks enforce
- **Allowed libraries:** only what Plugin Hub's standard build provides.
- **Forbidden APIs** fail the build (`config/hub-rules/disallowed.txt`).
- **Sensitive APIs** need an entry in the plugin's `sensitive-apis.txt` with a reason (`config/hub-rules/sensitive.txt`).
- **Shared code** is changed in `commons/` only, then copied with `syncCommons`.
- **Only approved kinds of file** may be committed (`config/leak-check/allowed-paths.txt`). No secrets, personal emails, drive paths, home folder paths or PC names.
- **Commit email:** commits must use a GitHub noreply address that's listed in `config/leak-check/allowed-commit-emails.txt` (`tools\Set-RepoIdentity.ps1`).

## Changelogs
Each plugin's `CHANGELOG.md` is public and written for players:
- Say what changed for them ("Overlay now hides in the bank").
- Leave out internal details: who did what, discussions, file paths, tool names, plans.

## Issues and logs
- Never attach raw RuneLite logs or uncropped screenshots: logs contain your login name.
- Copy only the relevant lines, with your name removed.
- Never share the `credentials.properties` file from your `.runelite` folder. It logs anyone in as you.

## Security problems
See [SECURITY.md](SECURITY.md). Please don't open a public issue for one.
