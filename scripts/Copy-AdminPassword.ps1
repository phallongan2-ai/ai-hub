[CmdletBinding()]
param()
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$OutputEncoding = [Text.Encoding]::UTF8

$dir = Join-Path $env:LOCALAPPDATA 'AI Hub'
$userFile = Join-Path $dir 'admin-username.txt'
$secretFile = Join-Path $dir 'admin-credential.dpapi'

if (-not (Test-Path -LiteralPath $secretFile)) {
    Write-Warning 'Protected admin credential file (admin-credential.dpapi) not found.'
    Write-Host 'If you previously created the administrator manually, use the credentials you chose then.'
    Write-Host 'If the database has no administrator, run Start-AI-Hub.bat to create one.'
    exit 1
}

$username = if (Test-Path -LiteralPath $userFile) { (Get-Content -Raw -LiteralPath $userFile -Encoding UTF8).Trim() } else { 'admin' }
$secure = ConvertTo-SecureString (Get-Content -Raw -LiteralPath $secretFile)
try {
    $plain = [Net.NetworkCredential]::new('', $secure).Password
    if ([string]::IsNullOrEmpty($plain)) {
        throw 'DPAPI could not decrypt the admin password.'
    }
    Set-Clipboard -Value $plain
} finally {
    $secure.Dispose()
    $plain = $null
}

Write-Host "Admin username: $username"
Write-Host 'The admin password has been copied to the Windows Clipboard.'
Write-Host 'Open http://localhost:8080/admin/login, enter the username, and paste the password (Ctrl+V).'
