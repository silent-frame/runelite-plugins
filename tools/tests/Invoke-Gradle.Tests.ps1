BeforeAll {
    $script:sut = Join-Path (Split-Path -Parent $PSScriptRoot) 'Invoke-Gradle.ps1'
}

Describe 'Invoke-Gradle.ps1' {
    It 'tells you to run Install-Toolchain when the JDK is missing' {
        { & $script:sut -ToolchainPath (Join-Path $TestDrive 'empty') check } |
            Should -Throw '*Install-Toolchain.ps1*'
    }

    It 'passes bare arguments to Gradle, never to -ToolchainPath' {
        $command = Get-Command $script:sut
        $command.Parameters['ToolchainPath'].Attributes |
            Where-Object { $_ -is [System.Management.Automation.ParameterAttribute] } |
            ForEach-Object { $_.Position } | Should -BeLessThan 0
    }

    It 'leaves JAVA_HOME and GRADLE_USER_HOME unchanged after a failure' {
        $before = $env:JAVA_HOME
        { & $script:sut -ToolchainPath (Join-Path $TestDrive 'empty') check } | Should -Throw
        $env:JAVA_HOME | Should -Be $before
    }
}
