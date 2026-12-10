<#
.SYNOPSIS
Publishes one plugin to its hub/<name> release branch and prints its Plugin Hub descriptor file.

.DESCRIPTION
Plugin Hub's packager builds a plugin from the top folder of a repo and has no setting for a
subfolder. So each plugin is released from its own branch, hub/<name>, whose top folder is
the contents of plugins/<name>. See docs/decisions/0002-monorepo-and-hub-branches.md.

Steps:
1. Checks that the working tree is clean and HEAD is on main.
2. Runs 'git subtree split --prefix plugins/<name>', which builds a history holding only
   that folder. The result is the same every time for the same main commits.
3. Updates the local branch hub/<name> and pushes it to origin (skipped with -WhatIf).
4. Outputs the text for the descriptor file plugins/<name> in the runelite/plugin-hub repo.

Run the check command first. Runs on Windows PowerShell 5.1 and PowerShell 7.

.PARAMETER Plugin
The plugin's folder name under plugins/.

.PARAMETER Remote
The git remote to push to. Defaults to origin.

.PARAMETER RepoRoot
The repo to release from. Defaults to this repo.

.EXAMPLE
.\tools\Publish-HubBranch.ps1 -Plugin my-plugin -WhatIf

.OUTPUTS
An object with Plugin, Branch, Commit, Pushed and Descriptor.
#>
[CmdletBinding(SupportsShouldProcess)]
param(
    [Parameter(Mandatory)]
    [ValidatePattern('^[a-z0-9]+(-[a-z0-9]+)*$')]
    [string]$Plugin,

    [ValidateNotNullOrEmpty()]
    [string]$Remote = 'origin',

    [ValidateScript({ Test-Path -LiteralPath $_ -PathType Container })]
    [string]$RepoRoot = (Split-Path -Parent $PSScriptRoot)
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Invoke-Git {
    # Runs git in the repo and throws on failure, so a failed step never looks like success.
    param([Parameter(ValueFromRemainingArguments)][string[]]$GitArgs)
    $out = & git -C $RepoRoot @GitArgs
    if ($LASTEXITCODE -ne 0) { throw "git $($GitArgs -join ' ') failed with exit code $LASTEXITCODE." }
    $out
}

function ConvertTo-HttpsCloneUrl {
    # The descriptor file only accepts https://github.com/<owner>/<repo>.git.
    param([string]$Url)
    if ($Url -match '^git@github\.com:(?<path>[^/]+/[^/]+?)(\.git)?$') { return "https://github.com/$($Matches.path).git" }
    if ($Url -match '^ssh://git@github\.com/(?<path>[^/]+/[^/]+?)(\.git)?$') { return "https://github.com/$($Matches.path).git" }
    if ($Url -match '^https://github\.com/(?<path>[^/]+/[^/]+?)(\.git)?$') { return "https://github.com/$($Matches.path).git" }
    throw "Remote URL '$Url' is not a GitHub repository URL."
}

$prefix = "plugins/$Plugin"
if (-not (Test-Path -LiteralPath (Join-Path $RepoRoot $prefix) -PathType Container)) {
    throw "No plugin folder $prefix."
}
if (Invoke-Git status --porcelain) {
    throw 'The working tree has uncommitted changes. Commit or stash them first.'
}
$branchNow = Invoke-Git rev-parse --abbrev-ref HEAD
if ($branchNow -ne 'main') {
    throw "Releases are made from main, but HEAD is on '$branchNow'."
}

$commit = (Invoke-Git subtree split --prefix $prefix --quiet | Select-Object -Last 1).Trim()
if ($commit -notmatch '^[0-9a-f]{40}$') {
    throw "git subtree split returned '$commit', not a commit hash."
}
$branch = "hub/$Plugin"
$repository = ConvertTo-HttpsCloneUrl (Invoke-Git remote get-url $Remote)

$pushed = $false
if ($PSCmdlet.ShouldProcess("$Remote $branch", "Point $branch at $commit and push it")) {
    Invoke-Git branch --force $branch $commit | Out-Null
    Invoke-Git push $Remote "refs/heads/${branch}:refs/heads/$branch" | Out-Null
    $pushed = $true
}

[pscustomobject]@{
    Plugin     = $Plugin
    Branch     = $branch
    Commit     = $commit
    Pushed     = $pushed
    Descriptor = "repository=$repository`ncommit=$commit"
}
