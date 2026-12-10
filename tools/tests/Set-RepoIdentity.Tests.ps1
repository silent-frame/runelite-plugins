BeforeAll {
    $script:sut = Join-Path (Split-Path -Parent $PSScriptRoot) 'Set-RepoIdentity.ps1'
}

Describe 'Set-RepoIdentity.ps1' {
    BeforeEach {
        $script:repo = Join-Path $TestDrive ([guid]::NewGuid().ToString('N'))
        git init --quiet $script:repo
    }

    It 'sets a noreply email for this repo only' {
        $result = & $script:sut -RepoRoot $script:repo -Name 'octocat' -Email '583231+octocat@users.noreply.github.com'

        $result.Email | Should -Be '583231+octocat@users.noreply.github.com'
        git -C $script:repo config --local user.email | Should -Be '583231+octocat@users.noreply.github.com'
    }

    It 'refuses an email that is not a GitHub noreply address' {
        { & $script:sut -RepoRoot $script:repo -Name 'octocat' -Email 'octocat@example.com' } |
            Should -Throw '*not a GitHub noreply address*'
        git -C $script:repo config --local user.email | Should -BeNullOrEmpty
    }

    It 'pins pushing and signing to the given key for this repo only' {
        # Placeholder files: the script only checks they exist and records their paths.
        $key = Join-Path $TestDrive 'test-key'
        Set-Content -LiteralPath $key -Value 'placeholder'
        Set-Content -LiteralPath "$key.pub" -Value 'placeholder'

        $result = & $script:sut -RepoRoot $script:repo -Name 'octocat' -Email 'octocat@users.noreply.github.com' -SshKeyPath $key

        $fwd = $key -replace '\\', '/'
        $result.SshCommand | Should -Be "ssh -i `"$fwd`" -o IdentitiesOnly=yes"
        $result.SigningKey | Should -Be "$fwd.pub"
        git -C $script:repo config --local gpg.format | Should -Be 'ssh'
        git -C $script:repo config --local commit.gpgsign | Should -Be 'true'
    }

    It 'refuses a key without its .pub file and changes nothing' {
        $key = Join-Path $TestDrive 'lonely-key'
        Set-Content -LiteralPath $key -Value 'placeholder'
        { & $script:sut -RepoRoot $script:repo -Name 'octocat' -Email 'octocat@users.noreply.github.com' -SshKeyPath $key } |
            Should -Throw '*must both exist*'
        git -C $script:repo config --local user.email | Should -BeNullOrEmpty
    }

    It 'changes nothing with -WhatIf' {
        & $script:sut -RepoRoot $script:repo -Name 'octocat' -Email 'octocat@users.noreply.github.com' -WhatIf
        git -C $script:repo config --local user.email | Should -BeNullOrEmpty
    }
}
