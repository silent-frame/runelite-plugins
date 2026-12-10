# Plugins

One folder per plugin. Each is released to Plugin Hub from its own `hub/<name>` branch (see
[ADR 0002](../docs/decisions/0002-monorepo-and-hub-branches.md)).

A plugin folder is created only after its design passes the design gate
([docs/plugin-design-template.md](../docs/plugin-design-template.md)), with:

```powershell
.\tools\Invoke-Gradle.ps1 newPlugin --name=my-plugin
```
