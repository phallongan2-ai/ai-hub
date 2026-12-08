[CmdletBinding()]
param([switch]$InitializeAdmin, [switch]$SeedSamples)
$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$jar = Get-Item -LiteralPath (Join-Path $project 'target\ai-hub-0.0.1-SNAPSHOT.jar') -ErrorAction SilentlyContinue
if (-not $jar) { throw 'Build the JAR first with .\mvnw.cmd clean verify from the ai-hub directory.' }
if (-not $env:DB_PASSWORD) {
    $env:DB_PASSWORD = [Environment]::GetEnvironmentVariable('DB_PASSWORD', 'User')
}
if (-not $env:DB_PASSWORD) { throw 'Run .\scripts\Setup-LocalMySql.ps1 first.' }

$oldUser = $env:AIHUB_ADMIN_USERNAME
$oldPassword = $env:AIHUB_ADMIN_PASSWORD
try {
    if ($InitializeAdmin) {
        $name = (Read-Host 'New AI Hub administrator username').Trim()
        if ($name.Length -lt 1 -or $name.Length -gt 80) { throw 'Enter an administrator username of 1 to 80 characters.' }
        $secure = Read-Host 'New AI Hub administrator password (12 characters minimum, 72 UTF-8 bytes maximum)' -AsSecureString
        try { $password = [Net.NetworkCredential]::new('', $secure).Password } finally { $secure.Dispose() }
        if ([string]::IsNullOrWhiteSpace($password) -or $password.Length -lt 12 -or [Text.Encoding]::UTF8.GetByteCount($password) -gt 72) {
            throw 'The administrator password does not meet the required length.'
        }
        $env:AIHUB_ADMIN_USERNAME = $name
        $env:AIHUB_ADMIN_PASSWORD = $password
    }
    $javaArgs = @('-jar', $jar.FullName)
    if ($SeedSamples) { $javaArgs += '--aihub.seed-samples=true' }
    & java @javaArgs
    if ($LASTEXITCODE -ne 0) { throw "AI Hub exited with code $LASTEXITCODE." }
} finally {
    [Environment]::SetEnvironmentVariable('AIHUB_ADMIN_USERNAME', $oldUser, 'Process')
    [Environment]::SetEnvironmentVariable('AIHUB_ADMIN_PASSWORD', $oldPassword, 'Process')
}
