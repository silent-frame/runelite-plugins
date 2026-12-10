## In plain words
<!-- What does this change, and why? Write it so someone new to development can follow. -->

## Lessons learned and open questions
<!-- Questions for the reviewer are welcome here. "Nothing" is a fine answer. -->

## Rules checked
- [ ] No plugin feature code without an approved design doc in `docs/designs/`
- [ ] Nothing here predicts or indicates boss mechanics, guides prayers or positioning, gives PvP information, automates input, or sends server actions (`docs/rules-reference.md`)
- [ ] Any new `sensitive-apis.txt` entry has a real reason, and I've read it back
- [ ] Coexistence: own config group only, everything registered through `PluginLifecycle`, no consumed events or changed menu entries that aren't ours, outside text through `SafeText`
- [ ] No AI-generated art, except the plugin's pixel-art sidebar icon
- [ ] No secrets, personal emails, paths, PC names or internal notes (changelog entries are player-facing)
- [ ] `.\tools\Invoke-Gradle.ps1 check` passes locally

## Tests performed
<!-- Commands run; for plugin changes, what you saw in the dev client. -->
