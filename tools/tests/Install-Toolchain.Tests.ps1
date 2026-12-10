BeforeAll {
    $script:sut = Join-Path (Split-Path -Parent $PSScriptRoot) 'Install-Toolchain.ps1'
}

Describe 'Install-Toolchain.ps1' {
    It 'deletes the download and installs nothing when the checksum does not match' {
        $target = Join-Path $TestDrive 'toolchain'
        # Stands in for the real download: writes a file whose hash can't match the pinned one.
        Mock Invoke-WebRequest { Set-Content -LiteralPath $OutFile -Value 'not a jdk' }

        { & $script:sut -Path $target } | Should -Throw '*Checksum mismatch*'

        Get-ChildItem -LiteralPath (Join-Path $target 'downloads') | Should -BeNullOrEmpty
        Join-Path $target 'temurin-11' | Should -Not -Exist
    }

    It 'skips the download when the pinned JDK is already present' {
        $target = Join-Path $TestDrive 'present'
        $javaHome = Join-Path $target 'temurin-11'
        New-Item -ItemType Directory -Force -Path $javaHome | Out-Null
        $pinned = ((Get-Content -LiteralPath $script:sut -Raw) -split "`n" |
            Where-Object { $_ -match "^\s*Sha256\s*=\s*'([0-9a-f]{64})'" } | Select-Object -First 1) -replace "^\s*Sha256\s*=\s*'([0-9a-f]{64})'.*$", '$1'
        Set-Content -LiteralPath (Join-Path $javaHome '.pinned-sha256') -Value $pinned.Trim()
        Mock Invoke-WebRequest { throw 'should not download' }

        $result = & $script:sut -Path $target

        $result.JavaHome | Should -Be $javaHome
        Should -Invoke Invoke-WebRequest -Times 0
    }

    It 'downloads nothing with -WhatIf' {
        $target = Join-Path $TestDrive 'whatif'
        Mock Invoke-WebRequest { throw 'should not download' }

        & $script:sut -Path $target -WhatIf

        Join-Path $target 'temurin-11' | Should -Not -Exist
        Should -Invoke Invoke-WebRequest -Times 0
    }
}
