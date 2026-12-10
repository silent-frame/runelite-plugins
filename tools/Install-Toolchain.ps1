<#
.SYNOPSIS
Downloads the pinned Temurin JDK 11 into this repo's .toolchain folder.

.DESCRIPTION
Puts a portable JDK into <repo>\.toolchain\temurin-11. Nothing is installed system-wide:
no installer, registry entry or PATH change. To uninstall, delete the .toolchain folder.

The download is checked against a SHA-256 value written in this script. If the file
doesn't match, it is deleted and the script stops, so a tampered or corrupted download
is never unpacked. See docs/decisions/0004-portable-toolchain.md.

Runs on Windows PowerShell 5.1 and PowerShell 7.

.PARAMETER Path
Folder to install into. Defaults to the repo's .toolchain folder.

.PARAMETER Force
Reinstall even if the pinned JDK is already present.

.EXAMPLE
.\tools\Install-Toolchain.ps1

.OUTPUTS
An object with JavaHome, Version and Sha256.
#>
[CmdletBinding(SupportsShouldProcess)]
param(
    [ValidateNotNullOrEmpty()]
    [string]$Path = (Join-Path (Split-Path -Parent $PSScriptRoot) '.toolchain'),

    [switch]$Force
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

# Pinned JDK. To update: take the new values from
# https://api.adoptium.net/v3/assets/latest/11/hotspot?architecture=x64&image_type=jdk&os=windows&vendor=eclipse
# and change them in a PR of their own.
$jdk = @{
    Version = 'jdk-11.0.33.1+1'
    Url     = 'https://github.com/adoptium/temurin11-binaries/releases/download/jdk-11.0.33.1%2B1/OpenJDK11U-jdk_x64_windows_hotspot_11.0.33.1_1.zip'
    Sha256  = 'e4018284a707cbf7b76ac0daaaa8cfad256fb3282a4b0c1d8b2da2e8f3d14fcb'
}

$javaHome = Join-Path $Path 'temurin-11'
$marker = Join-Path $javaHome '.pinned-sha256'

if (-not $Force -and (Test-Path -LiteralPath $marker) -and
    ((Get-Content -LiteralPath $marker -Raw).Trim() -eq $jdk.Sha256)) {
    Write-Verbose "Pinned JDK already present in $javaHome"
    return [pscustomobject]@{ JavaHome = $javaHome; Version = $jdk.Version; Sha256 = $jdk.Sha256 }
}

if (-not $PSCmdlet.ShouldProcess($javaHome, "Download and unpack $($jdk.Version)")) {
    return
}

$downloads = Join-Path $Path 'downloads'
New-Item -ItemType Directory -Force -Path $downloads | Out-Null
$zip = Join-Path $downloads ([IO.Path]::GetFileName(([uri]$jdk.Url).LocalPath))

# Windows PowerShell 5.1 defaults to old TLS versions that GitHub refuses.
[Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12
# The progress bar makes Invoke-WebRequest many times slower on 5.1.
$ProgressPreference = 'SilentlyContinue'

Invoke-WebRequest -Uri $jdk.Url -OutFile $zip -UseBasicParsing

$actual = (Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash.ToLowerInvariant()
if ($actual -ne $jdk.Sha256) {
    Remove-Item -LiteralPath $zip -Force
    throw "Checksum mismatch for $($jdk.Version): expected $($jdk.Sha256), got $actual. The download was deleted and nothing was installed."
}

$staging = Join-Path $Path 'staging'
if (Test-Path -LiteralPath $staging) { Remove-Item -LiteralPath $staging -Recurse -Force }
Expand-Archive -LiteralPath $zip -DestinationPath $staging

# The zip holds one top folder (e.g. jdk-11.0.33.1+1); it becomes temurin-11.
$top = @(Get-ChildItem -LiteralPath $staging -Directory)
if ($top.Count -ne 1) {
    throw "Expected one folder inside the JDK zip, found $($top.Count)."
}
if (Test-Path -LiteralPath $javaHome) { Remove-Item -LiteralPath $javaHome -Recurse -Force }
Move-Item -LiteralPath $top[0].FullName -Destination $javaHome
Remove-Item -LiteralPath $staging -Recurse -Force
Remove-Item -LiteralPath $zip -Force
Set-Content -LiteralPath $marker -Value $jdk.Sha256 -Encoding ASCII

[pscustomobject]@{ JavaHome = $javaHome; Version = $jdk.Version; Sha256 = $jdk.Sha256 }
