BeforeAll {
    $script:sut = Join-Path (Split-Path -Parent $PSScriptRoot) 'Publish-HubBranch.ps1'

    function Initialize-TestRepo {
        param([string]$Remote = 'git@github.com:example-owner/example-repo.git')
        $repo = Join-Path $TestDrive ([guid]::NewGuid().ToString('N'))
        git init --quiet -b main $repo
        git -C $repo config user.name 'test'
        git -C $repo config user.email 'test@users.noreply.github.com'
        git -C $repo config commit.gpgsign false
        New-Item -ItemType Directory -Force -Path (Join-Path $repo 'plugins/foo') | Out-Null
        Set-Content -LiteralPath (Join-Path $repo 'plugins/foo/README.md') -Value 'foo'
        Set-Content -LiteralPath (Join-Path $repo 'README.md') -Value 'root'
        git -C $repo add -A
        git -C $repo commit --quiet -m 'initial'
        git -C $repo remote add origin $Remote
        $repo
    }
}

Describe 'Publish-HubBranch.ps1' {
    It 'prints the descriptor and pushes nothing with -WhatIf' {
        $repo = Initialize-TestRepo

        $result = & $script:sut -RepoRoot $repo -Plugin foo -WhatIf

        $result.Pushed | Should -BeFalse
        $result.Commit | Should -Match '^[0-9a-f]{40}$'
        $result.Descriptor | Should -Be "repository=https://github.com/example-owner/example-repo.git`ncommit=$($result.Commit)"
        git -C $repo branch --list 'hub/foo' | Should -BeNullOrEmpty
    }

    It 'produces a split whose top folder is the plugin folder' {
        $repo = Initialize-TestRepo

        $result = & $script:sut -RepoRoot $repo -Plugin foo -WhatIf

        git -C $repo ls-tree --name-only $result.Commit | Should -Be @('README.md')
        git -C $repo show "$($result.Commit):README.md" | Should -Be 'foo'
    }

    It 'gives the same commit for the same history' {
        $repo = Initialize-TestRepo
        $first = & $script:sut -RepoRoot $repo -Plugin foo -WhatIf
        $second = & $script:sut -RepoRoot $repo -Plugin foo -WhatIf
        $second.Commit | Should -Be $first.Commit
    }

    It 'refuses to release with uncommitted changes' {
        $repo = Initialize-TestRepo
        Set-Content -LiteralPath (Join-Path $repo 'plugins/foo/README.md') -Value 'changed'
        { & $script:sut -RepoRoot $repo -Plugin foo -WhatIf } | Should -Throw '*uncommitted*'
    }

    It 'refuses a plugin folder that does not exist' {
        $repo = Initialize-TestRepo
        { & $script:sut -RepoRoot $repo -Plugin bar -WhatIf } | Should -Throw '*No plugin folder*'
    }

    It 'converts an https remote to the descriptor form' {
        $repo = Initialize-TestRepo -Remote 'https://github.com/example-owner/example-repo'
        $result = & $script:sut -RepoRoot $repo -Plugin foo -WhatIf
        $result.Descriptor | Should -BeLike 'repository=https://github.com/example-owner/example-repo.git*'
    }
}
