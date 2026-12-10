<#
.SYNOPSIS
Sets this repo's git identity: name, GitHub noreply email, and optionally the SSH key used to push and sign.

.DESCRIPTION
Every git commit records the author's name and email, and a signed commit carries the public half of the
signing key. GitHub publishes every account's public SSH keys, so a commit signed with a key from another
account points to that account. This repo is public, so any of these would link commits to that identity
for good.

This script sets, for this repo only (git config --local):
- user.name and user.email. It refuses any email that isn't a GitHub noreply address.
- With -SshKeyPath: core.sshCommand, so pushes from this repo use only that key, never keys from
  ssh-agent or other accounts. Also user.signingkey, gpg.format=ssh and commit.gpgsign/tag.gpgsign, so
  commits and tags are signed with that key.

CI also rejects commits whose email isn't listed in config/leak-check/allowed-commit-emails.txt.
See docs/decisions/0007-leak-prevention.md.

Find your noreply address on github.com: Settings > Emails, under "Keep my email address private".
Runs on Windows PowerShell 5.1 and PowerShell 7.

.PARAMETER Name
Your GitHub username.

.PARAMETER Email
Your GitHub noreply address, like 12345678+username@users.noreply.github.com.

.PARAMETER SshKeyPath
Path to the private SSH key for this GitHub account. Its public half (<path>.pub) must sit next to it,
and must be added to the same GitHub account as both an authentication key and a signing key.

.PARAMETER RepoRoot
The repo to configure. Defaults to this repo.

.EXAMPLE
.\tools\Set-RepoIdentity.ps1 -Name octocat -Email 583231+octocat@users.noreply.github.com

.EXAMPLE
.\tools\Set-RepoIdentity.ps1 -Name octocat -Email 583231+octocat@users.noreply.github.com -SshKeyPath ~/.ssh/octocat_ed25519
#>
[CmdletBinding(SupportsShouldProcess)]
param(
    [Parameter(Mandatory)]
    [ValidatePattern('^[A-Za-z0-9-]+$')]
    [string]$Name,

    [Parameter(Mandatory)]
    [ValidateScript({
            if ($_ -match '^([0-9]+\+)?[A-Za-z0-9-]+@users\.noreply\.github\.com$') { return $true }
            throw "'$_' is not a GitHub noreply address (like 12345678+username@users.noreply.github.com)."
        })]
    [string]$Email,

    [ValidateScript({
            if ((Test-Path -LiteralPath $_ -PathType Leaf) -and (Test-Path -LiteralPath "$_.pub" -PathType Leaf)) { return $true }
            throw "'$_' and '$_.pub' must both exist."
        })]
    [string]$SshKeyPath,

    [ValidateScript({ Test-Path -LiteralPath $_ -PathType Container })]
    [string]$RepoRoot = (Split-Path -Parent $PSScriptRoot)
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true

function Write-LocalGitConfig {
    param([string]$Key, [string]$Value)
    git -C $RepoRoot config --local $Key $Value
    if ($LASTEXITCODE -ne 0) { throw "git config $Key failed." }
}

function Read-LocalGitConfig {
    # git exits 1 when a key isn't set; that means "empty" here, not an error.
    param([string]$Key)
    $PSNativeCommandUseErrorActionPreference = $false
    $value = git -C $RepoRoot config --local --get $Key
    if ($LASTEXITCODE -gt 1) { throw "git config --get $Key failed." }
    $value
}

if ($PSCmdlet.ShouldProcess($RepoRoot, "Set git user.name=$Name and user.email=$Email for this repo")) {
    Write-LocalGitConfig user.name $Name
    Write-LocalGitConfig user.email $Email
}

if ($SshKeyPath -and $PSCmdlet.ShouldProcess($RepoRoot, "Use SSH key $SshKeyPath for pushing and signing in this repo")) {
    # Forward slashes: git runs ssh through a shell that treats backslashes as escapes.
    $key = (Resolve-Path -LiteralPath $SshKeyPath).Path -replace '\\', '/'
    # IdentitiesOnly: offer only this key, never other keys loaded in ssh-agent, which could log in as another account.
    Write-LocalGitConfig core.sshCommand "ssh -i `"$key`" -o IdentitiesOnly=yes"
    Write-LocalGitConfig gpg.format ssh
    Write-LocalGitConfig user.signingkey "$key.pub"
    Write-LocalGitConfig commit.gpgsign true
    Write-LocalGitConfig tag.gpgsign true
}

if (-not $WhatIfPreference) {
    [pscustomobject]@{
        Repo       = $RepoRoot
        Name       = (Read-LocalGitConfig user.name)
        Email      = (Read-LocalGitConfig user.email)
        SshCommand = (Read-LocalGitConfig core.sshCommand)
        SigningKey = (Read-LocalGitConfig user.signingkey)
    }
}
