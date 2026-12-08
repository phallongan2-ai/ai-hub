[CmdletBinding()]
param(
    [Parameter(Mandatory)][ValidateSet('Start','Stop','Status')][string]$Action,
    [switch]$NoBrowser,
    [switch]$NonInteractive
)
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8
$OutputEncoding = [Text.Encoding]::UTF8
$root = (Get-Item -LiteralPath (Split-Path -Parent $PSScriptRoot)).FullName
[xml]$pom = Get-Content -Raw -LiteralPath (Join-Path $root 'pom.xml')
$jar = Join-Path $root ("target\{0}-{1}.jar" -f $pom.project.artifactId, $pom.project.version)
$homeUrl = 'http://localhost:8080/'
# The marker identifies this installation and user even if Windows later reuses a PID.
$sid = [Security.Principal.WindowsIdentity]::GetCurrent().User.Value
$sha = [Security.Cryptography.SHA256]::Create()
try {
    $bytes = $sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($root.ToUpperInvariant() + '|' + $sid))
} finally { $sha.Dispose() }
$key = [BitConverter]::ToString($bytes, 0, 8).Replace('-', '').ToLowerInvariant()
$marker = "-Daihub.launcher=$key"
$runtime = Join-Path $env:LOCALAPPDATA "AI Hub\$key"
[IO.Directory]::CreateDirectory($runtime) | Out-Null
$stateFile = Join-Path $runtime 'server.json'
$log = Join-Path $runtime 'launcher.log'
$appLog = Join-Path $runtime 'application.log'
$seedStamp = Join-Path $runtime 'samples.initialized'
$adminSecret = $null

function Write-Note([string]$Message) {
    foreach ($secret in @($env:DB_PASSWORD, $adminSecret, $env:AIHUB_ADMIN_PASSWORD)) {
        if ($secret) { $Message = $Message.Replace($secret, '[redacted]') }
    }
    Write-Host $Message
    Add-Content -LiteralPath $log -Encoding UTF8 -Value ("{0:yyyy-MM-dd HH:mm:ss}  {1}" -f (Get-Date), $Message)
}

function Get-ManagedProcess {
    $stored = $null
    if (Test-Path -LiteralPath $stateFile) {
        try { $stored = Get-Content -Raw -LiteralPath $stateFile | ConvertFrom-Json } catch { }
    }
    $candidates = @(Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object {
        $_.CommandLine -and $_.ExecutablePath -and
        $_.CommandLine.IndexOf(" $marker ", [StringComparison]::OrdinalIgnoreCase) -ge 0 -and
        $_.CommandLine.IndexOf((' -jar "{0}" ' -f $jar), [StringComparison]::OrdinalIgnoreCase) -ge 0
    })
    if ($candidates.Count -gt 1) { throw 'Multiple JVMs were found for this installation. Check launcher.log and the Java processes.' }
    if ($candidates.Count -eq 0) { return $null }
    $found = $candidates[0]
    $time = $found.CreationDate.ToUniversalTime().Ticks.ToString()
    if ($stored -and $stored.pid -eq $found.ProcessId -and
        ($stored.startUtcTicks -ne $time -or $stored.java -ne $found.ExecutablePath -or $stored.jar -ne $jar)) {
        throw 'JVM ownership has changed. Check server.json and the process before continuing.'
    }
    return $found
}

function Save-Ownership($JavaProcess) {
    $record = [ordered]@{pid = $JavaProcess.ProcessId; startUtcTicks = $JavaProcess.CreationDate.ToUniversalTime().Ticks.ToString()
        java = $JavaProcess.ExecutablePath; jar = $jar}
    $record | ConvertTo-Json | Set-Content -LiteralPath ($stateFile + '.new') -Encoding UTF8
    Move-Item -LiteralPath ($stateFile + '.new') -Destination $stateFile -Force
}

function Get-PortOwners {
    @(Get-NetTCPConnection -State Listen -LocalPort 8080 -ErrorAction SilentlyContinue |
        Select-Object -ExpandProperty OwningProcess -Unique)
}

function Test-HomePage {
    $response = $null
    try {
        $request = [Net.HttpWebRequest]::Create('http://127.0.0.1:8080/')
        $request.Proxy = $null
        $request.Timeout = 2400
        $request.ReadWriteTimeout = 2400
        $request.AllowAutoRedirect = $false
        $response = $request.GetResponse()
        $reader = [IO.StreamReader]::new($response.GetResponseStream())
        try { $html = $reader.ReadToEnd() } finally { $reader.Dispose() }
        return ($response.StatusCode -eq 200 -and $html -match '<title>[^<]*AI Hub[^<]*</title>')
    } catch { return $false } finally { if ($response) { $response.Dispose() } }
}

function Wait-ForSite($JavaProcess) {
    $deadline = (Get-Date).AddSeconds(100)
    while ((Get-Date) -lt $deadline) {
        $live = Get-CimInstance Win32_Process -Filter ("ProcessId={0}" -f $JavaProcess.ProcessId)
        if (!$live -or $live.CreationDate -ne $JavaProcess.CreationDate) {
            throw "Java exited before the homepage was ready. See $appLog"
        }
        $owners = @(Get-PortOwners)
        if ($owners.Count -and ($owners.Count -ne 1 -or $owners[0] -ne $JavaProcess.ProcessId)) {
            throw "Port 8080 is in use (PID $($owners -join ', '))."
        }
        if ($owners.Count -and (Test-HomePage)) { return }
        Start-Sleep -Milliseconds 450
    }
    throw "The homepage did not return HTTP 200 within 100 seconds. Check $appLog and try again."
}

function Open-Site {
    Write-Note "AI Hub is ready at $homeUrl"
    if (!$NoBrowser) {
        try { Start-Process $homeUrl } catch { Write-Note "Open $homeUrl in your browser." }
    }
}

function Get-JavaHome21 {
    $onPath = Get-Command javac.exe -CommandType Application -ErrorAction SilentlyContinue
    $candidates = @([Environment]::GetEnvironmentVariable('JAVA_HOME','User'), $env:JAVA_HOME,
        [Environment]::GetEnvironmentVariable('JAVA_HOME','Machine'))
    if ($onPath) { $candidates += Split-Path -Parent (Split-Path -Parent $onPath.Source) }
    foreach ($candidate in $candidates) {
        if (!$candidate) { continue }
        $release = Join-Path $candidate 'release'
        if ((Test-Path -LiteralPath $release) -and
            (Select-String -LiteralPath $release -Pattern '^JAVA_VERSION="21(?:\.|")' -Quiet) -and
            (Test-Path -LiteralPath (Join-Path $candidate 'bin\javac.exe')) -and
            (Test-Path -LiteralPath (Join-Path $candidate 'bin\java.exe'))) { return $candidate }
    }
    throw 'JDK 21 is required. Set the Windows User JAVA_HOME variable to your JDK 21 directory and restart.'
}

function Test-MySqlReady {
    $services = @(Get-Service -Name 'MySQL*' -ErrorAction SilentlyContinue)
    if ($services.Count -gt 0) {
        $running = @($services | Where-Object { $_.Status -eq 'Running' })
        if ($running.Count -eq 0) {
            $names = ($services | Select-Object -ExpandProperty Name) -join ', '
            throw "MySQL service ($names) is stopped. Open Services or run 'net start MySQL80' as an administrator, then retry."
        }
    }
    $client = [Net.Sockets.TcpClient]::new()
    try {
        $task = $client.ConnectAsync('127.0.0.1', 3306)
        if (-not $task.Wait(2000) -or -not $client.Connected) {
            throw 'MySQL did not respond on port 3306. Check the MySQL80 Windows service and try again.'
        }
    } catch {
        if ($_.Exception.Message -like '*3306*') { throw }
        throw 'Could not connect to MySQL at 127.0.0.1:3306. Check that MySQL80 is running.'
    } finally {
        $client.Dispose()
    }
}

function Build-IfNeeded {
    $files = @(Get-Item -LiteralPath (Join-Path $root 'pom.xml')) + @(Get-ChildItem -LiteralPath (Join-Path $root 'src\main') -Recurse -File)
    if (Test-Path -LiteralPath $jar) {
        $built = (Get-Item -LiteralPath $jar).LastWriteTimeUtc
        if (!($files | Where-Object LastWriteTimeUtc -gt $built | Select-Object -First 1)) { return }
    }
    Write-Note 'Building the JAR with Maven Wrapper. The first build may require internet access.'
    Push-Location -LiteralPath $root
    try {
        # OneDrive may mark generated directories ReadOnly. Maven clean can then fail on Windows.
        $target = Join-Path $root 'target'
        if (Test-Path -LiteralPath $target) {
            $dir = Get-Item -LiteralPath $target
            if ($dir.FullName -ne $target -or $dir.LinkType) { throw 'Check the target directory path before building.' }
            $generatedDirs = @($dir) + @(Get-ChildItem -LiteralPath $target -Directory -Recurse -Force)
            foreach ($entry in $generatedDirs) {
                if ($entry.LinkType -or ($entry.FullName -ne $target -and
                    !$entry.FullName.StartsWith($target + '\', [StringComparison]::OrdinalIgnoreCase))) {
                    throw 'The target directory contains a link to another directory. Inspect it before building.'
                }
            }
            foreach ($entry in $generatedDirs) {
                if ($entry.Attributes -band [IO.FileAttributes]::ReadOnly) {
                    $entry.Attributes = $entry.Attributes -band (-bnot [IO.FileAttributes]::ReadOnly)
                }
            }
        }
        & .\mvnw.cmd clean verify
        if ($LASTEXITCODE -ne 0 -or !(Test-Path -LiteralPath $jar)) { throw 'Maven build failed. See this window and target\surefire-reports for details.' }
    } finally { Pop-Location }
}

function Request-Admin {
    if ($env:AIHUB_ADMIN_USERNAME -and $env:AIHUB_ADMIN_PASSWORD) {
        $userName = $env:AIHUB_ADMIN_USERNAME.Trim()
        $secret = $env:AIHUB_ADMIN_PASSWORD
    } else {
        if ($NonInteractive) { throw 'No administrator exists yet. Double-click Start-AI-Hub.bat to create one locally.' }
        $userName = (Read-Host 'New AI Hub admin username').Trim()
        $secure = Read-Host 'New password (at least 12 characters and at most 72 UTF-8 bytes)' -AsSecureString
        try { $secret = [Net.NetworkCredential]::new('', $secure).Password } finally { $secure.Dispose() }
    }
    if (!$userName -or $userName.Length -gt 80 -or [string]::IsNullOrWhiteSpace($secret) -or
        $secret.Length -lt 12 -or [Text.Encoding]::UTF8.GetByteCount($secret) -gt 72) {
        throw 'Use an admin username of 1-80 characters and a password of at least 12 characters and at most 72 UTF-8 bytes.'
    }
    return @{AIHUB_ADMIN_USERNAME=$userName; AIHUB_ADMIN_PASSWORD=$secret}
}

function Start-Server([string]$JavaHome, [hashtable]$Bootstrap, [bool]$Seed) {
    $executable = Join-Path $JavaHome 'bin\java.exe'
    # Explicit values isolate this process from terminal-specific Spring and QA overrides.
    $vars = @{}
    foreach ($name in @('SystemRoot','SystemDrive','WINDIR','TEMP','TMP','USERPROFILE','LOCALAPPDATA',
            'APPDATA','COMSPEC','PATH','USERNAME','USERDOMAIN','ProgramData','PROCESSOR_ARCHITECTURE','NUMBER_OF_PROCESSORS')) {
        $value = [Environment]::GetEnvironmentVariable($name)
        if ($value) { $vars[$name] = $value }
    }
    $vars['JAVA_HOME'] = $JavaHome
    $vars['DB_PASSWORD'] = $env:DB_PASSWORD
    foreach ($name in $Bootstrap.Keys) { $vars[$name] = $Bootstrap[$name] }
    $block = [string[]]@($vars.Keys | Sort-Object | ForEach-Object { "$_=$($vars[$_])" })
    $startup = New-CimInstance -ClassName Win32_ProcessStartup -ClientOnly -Property @{
        ShowWindow=[uint16]0; CreateFlags=[uint32](8 + 1024); EnvironmentVariables=$block
    }
    $seedValue = $Seed.ToString().ToLowerInvariant()
    $argsLine = ('"{0}" {1} -jar "{2}" --server.address=127.0.0.1 --server.port=8080 ' +
        '--spring.datasource.url=jdbc:mysql://localhost:3306/ai_hub_db --spring.datasource.username=aihub_user ' +
        '--spring.jpa.hibernate.ddl-auto=update --spring.jpa.show-sql=false --aihub.seed-samples={3} ' +
        '"--logging.file.name={4}"') -f $executable, $marker, $jar, $seedValue, $appLog
    $result = Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{
        CommandLine=$argsLine; CurrentDirectory=$root; ProcessStartupInformation=$startup
    }
    if ($result.ReturnValue -ne 0) { throw "Windows could not start Java (code $($result.ReturnValue))." }
    $process = Get-ManagedProcess
    if (!$process -or $process.ProcessId -ne $result.ProcessId) { throw "Could not verify the new JVM. See $appLog" }
    Save-Ownership $process
    Write-Note "Started JVM PID $($process.ProcessId). Waiting for the homepage."
    Wait-ForSite $process
    if ($Seed) { [IO.File]::WriteAllText($seedStamp, (Get-Date).ToString('o')) }
    Open-Site
}

function Stop-Server($JavaProcess) {
    # Hold the Windows process handle while re-checking identity, so a recycled PID cannot become the stop target.
    $process = [Diagnostics.Process]::GetProcessById($JavaProcess.ProcessId)
    try {
        $null = $process.Handle
        $confirmed = Get-ManagedProcess
        if (!$confirmed -or $confirmed.ProcessId -ne $process.Id -or $confirmed.CreationDate -ne $JavaProcess.CreationDate) {
            throw 'Could not confirm ownership of the AI Hub process to stop.'
        }
        $process.Kill()
        if (!$process.WaitForExit(10000)) { throw 'Java did not exit within 10 seconds. Check its status.' }
    } finally { $process.Dispose() }
    if (Test-Path -LiteralPath $stateFile) { Remove-Item -LiteralPath $stateFile }
    Write-Note 'AI Hub has stopped. MySQL is still running.'
}

$lock = $null
$exitCode = 0
try {
    # FileShare.None serializes start/stop across terminals and releases automatically on exit.
    $deadline = (Get-Date).AddSeconds(15)
    do {
        try { $lock = [IO.File]::Open((Join-Path $runtime 'launcher.lock'), 'OpenOrCreate', 'ReadWrite', 'None') }
        catch [IO.IOException] { Start-Sleep -Milliseconds 300 }
    } until ($lock -or (Get-Date) -ge $deadline)
    if (!$lock) { throw 'Another launcher is starting or stopping AI Hub. Wait for it to finish and try again.' }
    $owned = Get-ManagedProcess
    if (!$owned -and (Test-Path -LiteralPath $stateFile)) { Remove-Item -LiteralPath $stateFile }
    if ($Action -eq 'Stop') {
        if ($owned) { Stop-Server $owned } else { Write-Note 'The AI Hub instance managed by this launcher is already stopped.' }
    } elseif ($Action -eq 'Status') {
        if ($owned) {
            $ready = (@(Get-PortOwners) -contains $owned.ProcessId) -and (Test-HomePage)
            Write-Note "JVM PID $($owned.ProcessId), homepage ready = $ready."
        } else { Write-Note 'No JVM is managed by this launcher.' }
        Write-Host "Log directory: $runtime"
    } elseif ($owned) {
        Wait-ForSite $owned
        Save-Ownership $owned
        Open-Site
    } else {
        $owners = @(Get-PortOwners)
        if ($owners.Count) { throw "Port 8080 is in use (PID $($owners -join ', ')). Close the application holding the port and retry." }
        $env:JAVA_HOME = Get-JavaHome21
        $env:Path = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:Path
        Test-MySqlReady
        $dbPass = [Environment]::GetEnvironmentVariable('DB_PASSWORD','User')
        if (-not $dbPass) { $dbPass = [Environment]::GetEnvironmentVariable('DB_PASSWORD','Machine') }
        if (-not $dbPass) { $dbPass = $env:DB_PASSWORD }
        $env:DB_PASSWORD = $dbPass
        # These environment variables commonly point to temporary demo/test databases in developer terminals.
        foreach ($entry in @(Get-ChildItem Env: | Where-Object { $_.Name -match '^(SPRING_|AIHUB_TEST_|SERVER_)' })) {
            [Environment]::SetEnvironmentVariable($entry.Name, $null, 'Process')
        }
        if (!$env:DB_PASSWORD -and $NonInteractive) {
            throw 'DB_PASSWORD is missing from the Windows User environment. Run local MySQL setup and try again.'
        }
        $setup = Join-Path $PSScriptRoot 'Setup-LocalMySql.ps1'
        if (!$env:DB_PASSWORD) {
            $choice = Read-Host 'First MySQL setup: enter 1 if you know the aihub_user password, or 2 to configure it with a MySQL administrator'
            if ($choice -notin @('1','2')) { throw 'Restart the launcher and choose 1 or 2 to configure MySQL.' }
            $data = & $setup -ReadDataState -Initialize:($choice -eq '2')
        } else {
            $data = & $setup -ReadDataState
        }
        if (!$data -or $null -eq $data.HasAdmin -or $null -eq $data.HasTutorials -or $null -eq $data.HasDeals) {
            throw 'Could not verify the state of ai_hub_db. Check the MySQL setup script.'
        }
        Build-IfNeeded
        $bootstrap = @{}
        if (!$data.HasAdmin) { $bootstrap = Request-Admin; $adminSecret = $bootstrap.AIHUB_ADMIN_PASSWORD }
        $seed = !$data.HasTutorials -and !$data.HasDeals -and !(Test-Path -LiteralPath $seedStamp)
        Start-Server $env:JAVA_HOME $bootstrap $seed
    }
} catch {
    $exitCode = 1
    Write-Note $_.Exception.Message
    Write-Host "Log file: $log"
} finally {
    if ($lock) { $lock.Dispose() }
}
exit $exitCode
