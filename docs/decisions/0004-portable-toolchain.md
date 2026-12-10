# 0004. Portable, checksum-pinned build tools

**Date:** 2026-12-09
**Status:** Accepted

## Context
- Building needs a JDK (the Java compiler and runtime) and Gradle. Gradle then downloads the RuneLite client, Lombok and JUnit.
- We don't want system-wide installs on our PCs, and a tampered download must never be used.
- The RuneLite dev client needs a real Windows desktop, so builds can't move into a sandboxed Linux VM.

## Decision
- `tools/Install-Toolchain.ps1` downloads the Temurin JDK 11 zip. It checks the SHA-256 against a value written in the script, then unpacks it into the git-ignored `.toolchain/` folder in this repo.
- Nothing else is installed: no installer, registry entry or PATH change.
- `tools/Invoke-Gradle.ps1` points `JAVA_HOME` and `GRADLE_USER_HOME` at `.toolchain/` for one Gradle run only, then restores them.
- Every download is pinned:
  - **Gradle:** `distributionSha256Sum` in `gradle/wrapper/gradle-wrapper.properties`. The wrapper refuses a distribution whose checksum doesn't match.
  - **`gradle-wrapper.jar`:** matches the checksum gradle.org publishes for Gradle 8.10. CI re-checks it with `gradle/actions/wrapper-validation`.
  - **Libraries:** `gradle/verification-metadata.xml` lists a SHA-256 for every library file. Gradle stops the build if a download doesn't match.
  - **The RuneLite client version:** pinned in `gradle.properties` to the version in the `runelite/plugin-hub` repo's `runelite.version` file, instead of `latest.release`. Builds then repeat exactly and the pinned checksums stay valid.
- `settings.gradle` lets `net.runelite` packages come only from RuneLite's repository, and lets that repository serve nothing else. Projects can't add repositories.

## Consequences
- Uninstalling means deleting `.toolchain/`.
- Gradle, Lombok (which runs inside the compiler) and the dev client still run directly on Windows, not in a sandbox. We accept that because each one is checksum-pinned, widely used and needed for the dev client's window.
- The first library checksums were recorded on first download, over HTTPS ("trust on first use"). After that, any change to a file fails the build.
- Gradle 8.10 warns that Gradle 9 will need Java 17 or newer to run Gradle itself. Moving to Gradle 9 means installing JDK 17 into `.toolchain/` as well, and compiling for Java 11 through a Gradle toolchain setting. Plugin Hub's packager uses Java 11.
- RuneLite version bumps are deliberate PRs that update `gradle.properties` and `verification-metadata.xml` together.
- **Reversibility:** cheap. The scripts can be swapped for a regular JDK install at any time.

## Alternatives considered
- **System-wide JDK install.** It changes the machine for every program, and it's less obvious what's installed.
- **Build only in CI.** Nothing on the PC at all, but there would be no way to start the dev client and try a plugin.
- **Build in a WSL 2 sandbox.** Stronger isolation, but the dev client needs a Windows desktop.
