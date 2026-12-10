# runelite-plugins

Plugins for [RuneLite](https://runelite.net), the Old School RuneScape client, published on Plugin Hub.

_No plugins yet. Each one gets its own folder under [plugins/](plugins/) once its design is approved._

## How we build
We're two people: one with years of ops and security work, one learning development as we go. We use Claude Code (an AI coding assistant) for much of the writing. AI-assisted doesn't mean unreviewed, so the project is built around checks that don't depend on trusting anyone's code, ours or Claude's:

- **A design gate before any code.** Every plugin starts as a design doc that answers three questions. Does a plugin like it already exist (with links)? Does it follow Jagex's rules? Is it on RuneLite's rejected list? If a plugin already does it, we don't build ours. ([template](docs/plugin-design-template.md))
- **Two-person review.** Every change goes through a PR that the other person must approve, with checks passing. ([ADR 0005](docs/decisions/0005-two-person-review.md))
- **Automatic rule checks on the compiled code.** Every build reads what each plugin's compiled classes actually call. It fails on anything Plugin Hub forbids (reflection, native code, file access, our own network clients, input automation). Sensitive APIs are allowed only with a written reason. ([security model](docs/security-model.md))
- **Good neighbors.** Players run dozens of plugins together. Ours keep to their own settings, never swallow input or menu entries other plugins need, and remove everything they added when turned off.
- **No extra libraries.** Plugins use only what Plugin Hub's standard build provides, and every download is checksum-pinned.
- **A public repo kept clean.** A check blocks secrets, personal details and files that don't belong. ([ADR 0007](docs/decisions/0007-leak-prevention.md))

Decisions and their reasons are in [docs/decisions/](docs/decisions/).

## Getting started (Windows)
1. Install the build tools into this repo's `.toolchain\` folder. Nothing is installed system-wide.
   ```powershell
   .\tools\Install-Toolchain.ps1
   ```
2. Set this repo's git identity: your GitHub noreply address (GitHub: Settings > Emails), and the SSH key of the GitHub account you contribute with, used for pushing and signing:
   ```powershell
   .\tools\Set-RepoIdentity.ps1 -Name <github-username> -Email <id>+<github-username>@users.noreply.github.com -SshKeyPath <path-to-private-key>
   ```
   Your noreply address must also be listed in `config/leak-check/allowed-commit-emails.txt`. A maintainer adds it.
3. Optional: create `.leakcheck-local.txt` in the repo's top folder, listing your Windows username, PC name and real name, one per line. The leak check then refuses any file that contains them. The file itself is never committed.

## How to test
The check command (CI runs the same):
```powershell
.\tools\Invoke-Gradle.ps1 check
```
It compiles everything with warnings as errors and runs the tests. It also runs every `verify*` check (API rules, leaks, plugin layout, dependencies, commons copies, standalone build) and the tests of those checks.

If you changed anything in `tools\`, also run its Pester tests (needs Pester 5+):
```powershell
Invoke-Pester -Path tools\tests
```

## Common tasks
| Task | Command |
|---|---|
| New plugin (after its design is approved) | `.\tools\Invoke-Gradle.ps1 newPlugin --name=my-plugin` |
| Try a plugin in the dev client | `.\tools\Invoke-Gradle.ps1 :plugins:my-plugin:run` |
| Copy changed commons into every plugin | `.\tools\Invoke-Gradle.ps1 syncCommons` |
| Release a plugin | [docs/release.md](docs/release.md) |

## License
[BSD 2-Clause](LICENSE).
