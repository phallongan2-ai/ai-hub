[CmdletBinding()]
param(
    [switch]$Initialize,
    [ValidateRange(1, 65535)][int]$Port = 3306,
    [switch]$SessionOnly,
    [switch]$Interactive,
    [switch]$TestDatabase,
    [switch]$IncludeTests,
    [switch]$ReadDataState,
    [switch]$PromptForPassword
)
$ErrorActionPreference = 'Stop'
$mysqlCmd = Get-Command mysql.exe -CommandType Application -ErrorAction SilentlyContinue
if ($mysqlCmd) {
    $client = $mysqlCmd.Source
} else {
    $fallbackClient = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
    if (Test-Path -LiteralPath $fallbackClient) {
        $client = $fallbackClient
    } else {
        throw 'mysql.exe was not found. Install MySQL Server/Client 8.0 or add its bin directory to PATH.'
    }
}
$testSecretFile = Join-Path $env:LOCALAPPDATA 'AI Hub\diagnostics\test-credential.dpapi'

if ($Interactive) {
    $Host.UI.RawUI.WindowTitle = "AI Hub - MySQL localhost:$Port"
    Write-Host "AI HUB | Permanent MySQL | localhost:$Port"
    Write-Host '1 - I know the MySQL password for aihub_user.'
    Write-Host '2 - I know the MySQL administrator password (root). Prepare the application and test databases.'
    Write-Host 'Q - Close this setup.'
    do {
        $choice = (Read-Host 'Choose 1, 2 or Q').Trim()
        if ($choice -eq 'Q') { return }
        if ($choice -notin '1','2') { continue }
        try {
            if ($choice -eq '2') {
                & $PSCommandPath -Port $Port -Initialize -IncludeTests -SessionOnly:$SessionOnly
            } else {
                & $PSCommandPath -Port $Port -PromptForPassword -SessionOnly:$SessionOnly
            }
            return
        } catch {
            Write-Warning $_.Exception.Message
            Write-Host 'Choose again to retry, or use Q to close.'
        }
    } while ($true)
}

function Read-LocalPassword([string]$Prompt) {
    $secure = Read-Host $Prompt -AsSecureString
    try {
        $value = [Net.NetworkCredential]::new('', $secure).Password
        if ([string]::IsNullOrEmpty($value)) { throw 'A password is required.' }
        return $value
    } finally {
        $secure.Dispose()
    }
}

function Invoke-LocalSql([string]$Login, [string]$Password, [string]$Sql, [string]$Database) {
    if ($Login -notmatch '^[a-zA-Z0-9_.-]+$') { throw 'Invalid MySQL login name.' }
    $info = New-Object Diagnostics.ProcessStartInfo
    $info.FileName = $client
    $info.Arguments = "--no-defaults --protocol=TCP --host=localhost --port=$Port --connect-timeout=5 --user=$Login --batch --skip-column-names --raw"
    if ($Database) {
        if ($Database -notin 'ai_hub_db','ai_hub_test') { throw 'Unexpected database.' }
        $info.Arguments += " --database=$Database"
    }
    $info.UseShellExecute = $false
    $info.CreateNoWindow = $true
    $info.RedirectStandardInput = $true
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    $info.EnvironmentVariables['MYSQL_PWD'] = $Password
    $process = [Diagnostics.Process]::Start($info)
    try {
        $output = $process.StandardOutput.ReadToEndAsync()
        $errors = $process.StandardError.ReadToEndAsync()
        $process.StandardInput.WriteLine($Sql)
        $process.StandardInput.Close()
        $process.WaitForExit()
        if ($process.ExitCode -ne 0) {
            $code = [regex]::Match($errors.Result, 'ERROR \d+').Value
            throw "MySQL $code for $Login on localhost:$Port. Check the password, database and grants."
        }
        return $output.Result.TrimEnd()
    } finally {
        $process.Dispose()
    }
}

function Save-LocalPassword([string]$Variable, [string]$Password) {
    [Environment]::SetEnvironmentVariable($Variable, $Password, 'Process')
    if ($SessionOnly) { return }
    if ($Variable -eq 'AIHUB_TEST_DB_PASSWORD') {
        $null = [IO.Directory]::CreateDirectory((Split-Path -Parent $testSecretFile))
        $secure = ConvertTo-SecureString -String $Password -AsPlainText -Force
        try { [IO.File]::WriteAllText($testSecretFile, (ConvertFrom-SecureString $secure)) }
        finally { $secure.Dispose() }
    } elseif ([Environment]::GetEnvironmentVariable($Variable, 'User') -cne $Password) {
        [Environment]::SetEnvironmentVariable($Variable, $Password, 'User')
    }
}

if ($Initialize) {
    $operator = Read-Host 'MySQL administrative username [root]'
    if (-not $operator) { $operator = 'root' }
    $operatorPassword = Read-LocalPassword "MySQL password for $operator"
    $version = Invoke-LocalSql $operator $operatorPassword 'SELECT VERSION();'
    if ($version -notmatch '^8\.') { throw "MySQL 8.x required, found $version." }
}
function Set-DatabaseAccess([string]$Database, [string]$Login, [string]$Variable) {
    $appPassword = [Environment]::GetEnvironmentVariable($Variable, 'Process')
    if (-not $appPassword -and -not $SessionOnly -and -not $PromptForPassword) {
        if ($Variable -eq 'AIHUB_TEST_DB_PASSWORD' -and (Test-Path -LiteralPath $testSecretFile)) {
            $secure = ConvertTo-SecureString (Get-Content -Raw -LiteralPath $testSecretFile)
            try { $appPassword = [Net.NetworkCredential]::new('', $secure).Password } finally { $secure.Dispose() }
        } else {
            $appPassword = [Environment]::GetEnvironmentVariable($Variable, 'User')
        }
    }
    if ($PromptForPassword) { $appPassword = $null }
    if ($Initialize) {
        $hasUser = Invoke-LocalSql $operator $operatorPassword "SELECT COUNT(*) FROM mysql.user WHERE User='$Login' AND Host='localhost';"
        $null = Invoke-LocalSql $operator $operatorPassword "CREATE DATABASE IF NOT EXISTS $Database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
        if ($hasUser -eq '0') {
            $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
            $bytes = New-Object byte[] 32
            try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
            $appPassword = 'Aa1!' + [Convert]::ToBase64String($bytes)
            $null = Invoke-LocalSql $operator $operatorPassword "CREATE USER '$Login'@'localhost' IDENTIFIED BY '$appPassword';"
            Save-LocalPassword $Variable $appPassword
        }
    }
    if (-not $appPassword) { $appPassword = Read-LocalPassword "Existing MySQL password for $Login" }
    $identity = Invoke-LocalSql $Login $appPassword 'SELECT CURRENT_USER();'
    if ($identity -ne "$Login@localhost") { throw "Unexpected MySQL account $identity." }

    $partialRevokes = Invoke-LocalSql $Login $appPassword 'SELECT @@partial_revokes;'
    $quote = [char]96
    $scopeName = if ($partialRevokes -eq '1') { $Database } else { $Database.Replace('_', '\_') }
    $scope = "$quote$scopeName$quote.*"
    $legacyScope = "$quote$Database$quote.*"
    $required = 'SELECT','INSERT','UPDATE','DELETE','CREATE','ALTER','INDEX','REFERENCES'
    if ($Initialize) {
        $permissions = $required -join ', '
        $null = Invoke-LocalSql $operator $operatorPassword "GRANT $permissions ON $scope TO '$Login'@'localhost';"
    }
    $info = Invoke-LocalSql $Login $appPassword 'SELECT CONCAT_WS(CHAR(9),DATABASE(),VERSION());' $Database
    $parts = $info.Split([char]9)
    if ($parts.Count -ne 2 -or $parts[0] -ne $Database -or $parts[1] -notmatch '^8\.') {
        throw "Expected MySQL 8.x on $Database."
    }

    $grants = (Invoke-LocalSql $Login $appPassword 'SHOW GRANTS;') -split '\r?\n'
    $granted = @()
    $otherScope = $false
    foreach ($grant in $grants) {
        if ($grant.StartsWith('GRANT USAGE ON *.* TO ')) { continue }
        if ($grant -notmatch '^GRANT (.+?) ON (.+?) TO ') { $otherScope = $true; continue }
        $privileges = $Matches[1] -split ', '
        $grantScope = $Matches[2]
        if ($grantScope -cne $scope) { $otherScope = $true }
        if ($grantScope -in $scope, $legacyScope, '*.*') { $granted += $privileges }
    }
    if ($otherScope) {
        if ($Database -eq 'ai_hub_test') {
            throw 'The test account has access outside its exact test schema. Ask the MySQL administrator to review the grants before running write tests.'
        }
        Write-Warning "Existing grants for $Login extend beyond the exact $Database schema. Review these grants with your MySQL administrator."
    }
    $missing = @($required | Where-Object { $_ -notin $granted })
    if ($missing.Count -gt 0 -and 'ALL PRIVILEGES' -notin $granted) {
        throw ('Missing database permissions: ' + ($missing -join ', ') + '. Run with -Initialize.')
    }
    Save-LocalPassword $Variable $appPassword
    Write-Host ("MySQL {0} | localhost:{1} | {2} | {3} | database grants verified." -f $parts[1],$Port,$Database,$identity)
    if (-not $SessionOnly -and $Variable -eq 'AIHUB_TEST_DB_PASSWORD') {
        Write-Host 'The test login is saved with Windows DPAPI for the current Windows user.'
    } elseif (-not $SessionOnly) {
        Write-Host "$Variable is available in this PowerShell session and the Windows User environment."
    }
}

if ($TestDatabase) {
    Set-DatabaseAccess 'ai_hub_test' 'aihub_test_user' 'AIHUB_TEST_DB_PASSWORD'
    return
}
Set-DatabaseAccess 'ai_hub_db' 'aihub_user' 'DB_PASSWORD'
if ($ReadDataState) {
    $found = (Invoke-LocalSql 'aihub_user' $env:DB_PASSWORD "SELECT table_name FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name IN ('admins','tutorials','ai_deals');" 'ai_hub_db') -split '\r?\n'
    $expressions = foreach ($table in 'admins','tutorials','ai_deals') {
        if ($table -in $found) { "(SELECT COUNT(*) FROM $table)" } else { '0' }
    }
    $counts = (Invoke-LocalSql 'aihub_user' $env:DB_PASSWORD ('SELECT '+($expressions -join ',')+';') 'ai_hub_db').Split([char]9)
    [pscustomobject]@{
        HasAdmin      = [long]$counts[0] -gt 0
        HasTutorials  = [long]$counts[1] -gt 0
        HasDeals      = [long]$counts[2] -gt 0
        AdminCount    = [long]$counts[0]
        TutorialCount = [long]$counts[1]
        DealCount     = [long]$counts[2]
    }
}
if ($IncludeTests) {
    try { Set-DatabaseAccess 'ai_hub_test' 'aihub_test_user' 'AIHUB_TEST_DB_PASSWORD' }
    catch { Write-Warning ("Application access is ready. Test database setup: " + $_.Exception.Message) }
}
