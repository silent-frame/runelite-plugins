# Glossary

Terms used in this repo, in plain words. Add a term whenever a review question shows one was unclear.

| Term | Meaning |
|---|---|
| **ADR** | Architecture decision record: a short note in `docs/decisions/` explaining a choice that's hard to undo, and why we made it. |
| **Branch** | A separate line of changes in git. Work happens on a branch, then merges into `main` through a PR. |
| **Branch protection** | GitHub settings on `main` that refuse changes without a PR, an approval and a passing check. |
| **Check command** | The one command that runs every test and check (README, "How to test"). CI runs the same thing. |
| **CI** | Continuous integration: GitHub runs the checks on every PR automatically (`.github/workflows/`). |
| **Client thread** | The one thread that runs the game in RuneLite. Anything slow on it freezes the game for every plugin. |
| **Commons** | Our shared code in `commons/`, copied into each plugin by `syncCommons`. |
| **Config group** | The name RuneLite stores a plugin's settings under. Ours are `silentframe-<plugin>`. |
| **Constant pool** | The list inside each compiled class of every class, method and field it uses. `verifyHubRules` reads it. |
| **Descriptor file** | `plugins/<name>` in the `runelite/plugin-hub` repo: which repo and commit Plugin Hub builds. |
| **Dev client** | RuneLite started from this repo with `run`, in developer mode, with our unpublished plugin loaded. |
| **Gradle** | The build tool: compiles the code, runs tests and checks, downloads libraries. Started through `tools\Invoke-Gradle.ps1`. |
| **Hub branch** | `hub/<name>`: a branch holding only one plugin's folder, which Plugin Hub builds. |
| **JDK** | Java Development Kit: the Java compiler and runtime. Ours lives in `.toolchain\`. |
| **Overlay** | Something a plugin draws on top of the game screen. |
| **Plugin Hub** | RuneLite's in-client plugin store. |
| **PR** | Pull request: a proposed change, reviewed before it merges into `main`. |
| **Sensitive API** | A RuneLite or Java feature a plugin may use only with a written reason in `sensitive-apis.txt`, because misuse breaks rules or other plugins. |
| **Standard build mode** | `build=standard`: Plugin Hub builds the plugin with its own fixed build file, not ours. |
| **Vendoring** | Copying shared code into each project that uses it, instead of linking to it. |
