<#
.SYNOPSIS
Runs this repo's Gradle wrapper with the portable JDK from .toolchain.

.DESCRIPTION
Sets JAVA_HOME and GRADLE_USER_HOME to folders inside <repo>\.toolchain, runs
gradlew.bat with the given arguments, then puts both variables back the way they were.
Gradle's downloads and caches therefore stay inside .toolchain too.

Run tools\Install-Toolchain.ps1 once first. Runs on Windows PowerShell 5.1 and PowerShell 7.

.PARAMETER GradleArgs
Arguments passed to Gradle, for example: check, or :plugins:my-plugin:run

.PARAMETER ToolchainPath
Folder that Install-Toolchain.ps1 installed into. Defaults to the repo's .toolchain folder.

.EXAMPLE
.\tools\Invoke-Gradle.ps1 check

.EXAMPLE
.\tools\Invoke-Gradle.ps1 newPlugin -Pname=my-plugin
#>
# PositionalBinding off: every bare argument goes to Gradle, never to -ToolchainPath.
[CmdletBinding(PositionalBinding = $false)]
param(
    [Parameter(ValueFromRemainingArguments)]
    [string[]]$GradleArgs = @(),

    [ValidateNotNullOrEmpty()]
    [string]$ToolchainPath = (Join-Path (Split-Path -Parent $PSScriptRoot) '.toolchain')
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$javaHome = Join-Path $ToolchainPath 'temurin-11'
$javaExe = Join-Path (Join-Path $javaHome 'bin') 'java.exe'
if (-not (Test-Path -LiteralPath $javaExe)) {
    throw "No JDK found in $javaHome. Run tools\Install-Toolchain.ps1 first."
}

$saved = @{ JAVA_HOME = $env:JAVA_HOME; GRADLE_USER_HOME = $env:GRADLE_USER_HOME }
try {
    $env:JAVA_HOME = $javaHome
    $env:GRADLE_USER_HOME = Join-Path $ToolchainPath 'gradle-home'
    Push-Location -LiteralPath $repoRoot
    try {
        & (Join-Path $repoRoot 'gradlew.bat') @GradleArgs
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle failed with exit code $LASTEXITCODE."
        }
    }
    finally {
        Pop-Location
    }
}
finally {
    $env:JAVA_HOME = $saved.JAVA_HOME
    $env:GRADLE_USER_HOME = $saved.GRADLE_USER_HOME
}
