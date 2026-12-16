# 服务生命周期统一入口。读取 services.tsv，按依赖、端口和健康状态调度各实例。
param(
    [Parameter(Mandatory=$true)][string]$Action,
    [Alias('Services')][string[]]$Service,
    [switch]$BackendOnly,
    [switch]$SkipBuild,
    [switch]$Build,
    [switch]$HystrixDemo,
    # 可指定测试库的 JDBC 地址；Parallel 控制并发启动数。
    [string]$TestDatabaseUrl,
    [ValidateRange(1, 3600)][int]$ReadyTimeoutSeconds = 180,
    [ValidateRange(1, 32)][int]$Parallel = 4
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$runtime = Join-Path $root '.runtime'
[void](New-Item -ItemType Directory -Path $runtime -Force)
$manifest = [ordered]@{}
Get-Content -LiteralPath (Join-Path $PSScriptRoot 'services.tsv') -Encoding UTF8 |
    Where-Object { $_ -and !$_.StartsWith('#') } | ForEach-Object {
        $name, $component, $port, $depends, $app, $flags, $demoFlags = $_ -split '\|', 7
        $front = $name.EndsWith('-web')
        $directory = if ($front) { Join-Path $root "gouyan-web\$component" } else { Join-Path $root "gouyan-cloud\$component" }
        $databaseService = $name -in @('actor','auth','cinema','hall','movie-a','movie-b','admin','bill')
        $mode = if ($databaseService -and $TestDatabaseUrl) { 'normal-db-test' } elseif ($databaseService) { 'normal-db-normal' } else { 'normal' }
        if ($HystrixDemo -and $demoFlags) {
            $flags = "$flags $demoFlags"
            $mode = if ($TestDatabaseUrl) { 'hystrix-demo-db-test' } else { 'hystrix-demo-db-normal' }
        }
        if ($component -eq 'gouyan-movie' -and $env:DEMO_SCHEDULE_ENABLED -eq 'true') {
            $mode = "$mode-schedule"
        }
        $manifest[$name] = [pscustomobject]@{
            Name=$name; Port=[int]$port; Depends=@($depends -split ',' | Where-Object { $_ })
            App=$app; Front=$front; Directory=$directory; Flags=$flags.Trim(); Mode=$mode
            Database=$databaseService; PortFromProfile=($component -eq 'gouyan-movie')
            Jar=(Join-Path $directory "target\$component-0.0.1-SNAPSHOT-exec.jar")
            Record=(Join-Path $runtime "$name.windows.json"); Log=(Join-Path $runtime "$name.log")
        }
    }
foreach ($name in $Service) {
    if (!$manifest.Contains($name)) { throw "Unknown service: $name" }
}
$databaseMode = if ($TestDatabaseUrl) { 'test' } else { 'normal' }
$databaseUrl = 'jdbc:mysql://127.0.0.1:3306/movie?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8'
# 在启动依赖数据库的服务前测试连接配置。
function Test-DatabaseConnection {
    $hostName = '127.0.0.1'; $tcpPort = 3306; $databaseName = 'movie'
    if ($TestDatabaseUrl) {
        if (!$TestDatabaseUrl.StartsWith('jdbc:mysql://')) { throw '-TestDatabaseUrl must be a jdbc:mysql:// URL' }
        $uri = [Uri]$TestDatabaseUrl.Substring(5)
        if ($uri.UserInfo -or $TestDatabaseUrl -match '(?i)[?&]password=') { throw 'Credentials are forbidden in -TestDatabaseUrl; use MYSQL_PASSWORD' }
        $hostName = $uri.Host; $tcpPort = if ($uri.IsDefaultPort) { 3306 } else { $uri.Port }; $databaseName = $uri.AbsolutePath.Trim('/')
        if (!$hostName -or !$databaseName -or $databaseName -eq 'movie') { throw 'Test mode requires an explicit non-movie database' }
        $script:databaseUrl = $TestDatabaseUrl
    }
    Remove-Item Env:SPRING_DATASOURCE_DRUID_URL -ErrorAction SilentlyContinue
    Remove-Item Env:MYSQL_TCP_PORT -ErrorAction SilentlyContinue
    $mysql = Get-Command mysql.exe -ErrorAction SilentlyContinue
    if (!$mysql) { $mysql = Get-Command mysql -ErrorAction SilentlyContinue }
    if (!$mysql) { throw 'mysql client is required for database preflight' }
    Write-Host "[DB] mode=$databaseMode host=$hostName port=$tcpPort database=$databaseName user=root"
    $previousPassword = $env:MYSQL_PWD
    try {
        $env:MYSQL_PWD = $env:MYSQL_PASSWORD
        & $mysql.Source '--protocol=TCP' '--connect-timeout=5' "--host=$hostName" "--port=$tcpPort" '--user=root' "--database=$databaseName" '--batch' '--skip-column-names' '--execute=SELECT 1' | Out-Null
        if ($LASTEXITCODE) { throw "[DB ERROR] Cannot connect to ${hostName}:${tcpPort}/${databaseName} as root; no fallback was attempted" }
    } finally { $env:MYSQL_PWD = $previousPassword }
}
$requested = if ($Service) { $Service } else { $manifest.Keys | Where-Object { !$BackendOnly -or !$manifest[$_].Front } }
$selected = New-Object 'System.Collections.Generic.HashSet[string]'
function Select-Service($name, [bool]$includeDependencies) {
    if ($selected.Add($name) -and $includeDependencies) {
        foreach ($dependency in $manifest[$name].Depends) { Select-Service $dependency $true }
    }
}
foreach ($name in $requested) { Select-Service $name ($Action -in @('start-all', 'restart')) }

# 读取系统监听端口供状态检查和冲突判断使用。
function Get-Listeners {
    $listeners = @{}
    Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | ForEach-Object {
        $listeners[[int]$_.LocalPort] += @([int]$_.OwningProcess)
    }
    return $listeners
}
function Get-OwnedProcess($entry) {
    if (!(Test-Path -LiteralPath $entry.Record)) { return }
    $record = Get-Content -LiteralPath $entry.Record -Raw -Encoding UTF8 | ConvertFrom-Json
    $process = Get-Process -Id $record.Id -ErrorAction SilentlyContinue
    if ($process -and $process.StartTime.ToUniversalTime().Ticks.ToString() -eq $record.StartTicks) {
        return $process
    }
}
# 检查已有构建产物和输入，按参数决定复用或执行 Maven。
function Build-Backend {
    $stamp = Join-Path $runtime 'build.windows.stamp'
    $missing = @($selected | Where-Object { !$manifest[$_].Front -and !(Test-Path -LiteralPath $manifest[$_].Jar) })
    if ($SkipBuild) {
        if ($missing.Count) { throw "Missing executable JAR: $missing" }
        return
    }
    $cloud = Join-Path $root 'gouyan-cloud'
    if (!$Build -and $Action -ne 'build' -and !$missing.Count -and (Test-Path -LiteralPath $stamp)) {
        $stampTime = (Get-Item -LiteralPath $stamp).LastWriteTimeUtc
        $changed = Get-ChildItem -LiteralPath $cloud -Recurse -File | Where-Object {
            $_.LastWriteTimeUtc -gt $stampTime -and ($_.Name -eq 'pom.xml' -or $_.FullName -match '[\\/]src[\\/]')
        } | Select-Object -First 1
        if (!$changed) { Write-Host '[BUILD] cached'; return }
    }
    $started = [datetime]::UtcNow
    & mvn -B -f (Join-Path $cloud 'pom.xml') '-DskipTests' package
    if ($LASTEXITCODE) { throw "Maven failed: $LASTEXITCODE" }
    [void](New-Item -ItemType File -Path $stamp -Force)
    (Get-Item -LiteralPath $stamp).LastWriteTimeUtc = $started
}

Add-Type -AssemblyName System.Net.Http
$http = New-Object System.Net.Http.HttpClient
$http.Timeout = [TimeSpan]::FromSeconds(3)
function Get-Probe($entry) {
    $path = if ($entry.Front) { '/' } else { '/actuator/health' }
    $tasks = @($http.GetStringAsync("http://127.0.0.1:$($entry.Port)$path"))
    if ($entry.App) {
        foreach ($peer in 7001,7002) {
            $url = "http://127.0.0.1:$peer/eureka/apps/$($entry.App)"
            $request = [System.Net.Http.HttpRequestMessage]::new([System.Net.Http.HttpMethod]::Get, $url)
            $request.Headers.Accept.ParseAdd('application/xml')
            $tasks += $http.SendAsync($request)
        }
    }
    return $tasks
}
function Test-Probe($entry, $tasks) {
    try {
        $response = $tasks[0].GetAwaiter().GetResult()
        if (!$entry.Front -and ($response | ConvertFrom-Json).status -ne 'UP') { return $false }
        for ($index = 1; $index -lt $tasks.Count; $index++) {
            $reply = $tasks[$index].GetAwaiter().GetResult()
            try {
                if (!$reply.IsSuccessStatusCode) { return $false }
                $registry = [xml]$reply.Content.ReadAsStringAsync().GetAwaiter().GetResult()
            } finally { $reply.Dispose() }
            $up = $registry.application.instance | Where-Object {
                $_.status -eq 'UP' -and $_.port.'#text' -eq "$($entry.Port)"
            }
            if (!$up) { return $false }
        }
        return $true
    } catch { return $false }
}
function Start-ServiceProcess($entry) {
    if ($entry.Front) {
        $lockfile = Join-Path $entry.Directory 'package-lock.json'
        $package = Join-Path $entry.Directory 'package.json'
        $signature = (Get-FileHash -LiteralPath $lockfile).Hash + (Get-FileHash -LiteralPath $package).Hash
        $cache = Join-Path $runtime "$($entry.Name).dependencies.windows"
        $cli = 'node_modules\@vue\cli-service\bin\vue-cli-service.js'
        if (!(Test-Path -LiteralPath (Join-Path $entry.Directory $cli)) -or
            !(Test-Path -LiteralPath $cache) -or (Get-Content -LiteralPath $cache) -ne $signature) {
            Push-Location -LiteralPath $entry.Directory
            try {
                & npm.cmd ci
                if ($LASTEXITCODE) { throw "npm ci failed: $($entry.Name)" }
                Set-Content -LiteralPath $cache -Value $signature
            } finally { Pop-Location }
        }
        $executable = 'node.exe'
        $arguments = "$cli serve --port $($entry.Port)"
    } else {
        $executable = 'java.exe'
        $databaseArgument = if ($entry.Database) { " --spring.datasource.druid.url=`"$databaseUrl`"" } else { '' }
        $portArgument = if ($entry.PortFromProfile) { '' } else { " --server.port=$($entry.Port)" }
        $arguments = "-jar `"$($entry.Jar)`"$portArgument $($entry.Flags)$databaseArgument"
    }
    if ($entry.Name -eq 'auth') {
        . (Join-Path $PSScriptRoot 'mail-env.ps1')
        Import-GouyanMailEnvironment -RuntimeDirectory $runtime
    }
    $process = Start-Process -FilePath $executable -ArgumentList $arguments -WorkingDirectory $entry.Directory -PassThru -WindowStyle Hidden -RedirectStandardOutput $entry.Log -RedirectStandardError "$($entry.Log).stderr"
    $record = @{
        Id=$process.Id; StartTicks=$process.StartTime.ToUniversalTime().Ticks.ToString()
        Name=$entry.Name; Jar=$entry.Jar; Arguments=$arguments; Mode=$entry.Mode
    }
    $record | ConvertTo-Json | Set-Content -LiteralPath $entry.Record -Encoding UTF8
    Set-Content -LiteralPath (Join-Path $runtime "$($entry.Name).pid") -Value $process.Id
    return $process
}
function Stop-ServiceSet($names) {
    $remaining = @($names)
    while ($remaining.Count) {
        $batch = @($remaining | Where-Object {
            $candidate = $_
            !($remaining | Where-Object { $manifest[$_].Depends -contains $candidate })
        })
        $kills = @()
        foreach ($name in $batch) {
            $entry = $manifest[$name]
            $process = Get-OwnedProcess $entry
            if (!$process) { continue }
            if ($process.CloseMainWindow()) {
                [void]$process.WaitForExit(3000)
                $process = Get-OwnedProcess $entry
            }
            if ($process) {
                Write-Host "[FORCE] $name PID=$($process.Id) (no usable Windows close window)"
                $kills += Start-Process taskkill.exe -ArgumentList "/PID $($process.Id) /T /F" -NoNewWindow -PassThru
            }
        }
        foreach ($kill in $kills) { [void]$kill.WaitForExit(5000) }
        $remaining = @($remaining | Where-Object { $_ -notin $batch })
    }
    $listeners = Get-Listeners
    $occupied = @()
    foreach ($name in $names) {
        $entry = $manifest[$name]
        if ($listeners.ContainsKey($entry.Port) -or (Get-OwnedProcess $entry)) { $occupied += $name }
        else {
            Remove-Item -LiteralPath $entry.Record -ErrorAction SilentlyContinue
            Remove-Item -LiteralPath (Join-Path $runtime "$name.pid") -ErrorAction SilentlyContinue
        }
    }
    if ($occupied.Count) { throw "Process or listener remains: $occupied" }
}

$created = New-Object 'System.Collections.Generic.List[string]'
$lock = $null
try {
    if ($Action -in @('start-all','restart','stop-all','build')) {
        $lock = [IO.File]::Open((Join-Path $runtime 'manage.windows.lock'), 'OpenOrCreate', 'ReadWrite', 'None')
    }
    switch ($Action) {
        'build' { Build-Backend; break }
        'logs' { foreach ($name in $requested) { Get-Content -LiteralPath $manifest[$name].Log -Tail 50 }; break }
        'stop-all' { Stop-ServiceSet $requested; break }
        'status' {
            $listeners = Get-Listeners
            $checks = @{}
            foreach ($name in $requested) {
                $entry = $manifest[$name]
                $process = Get-OwnedProcess $entry
                if ($process -and $listeners[$entry.Port] -contains $process.Id) { $checks[$name] = @(Get-Probe $entry) }
            }
            foreach ($name in $requested) {
                $entry = $manifest[$name]
                $state = if ($checks[$name] -and (Test-Probe $entry $checks[$name])) { 'UP' }
                    elseif (Get-OwnedProcess $entry) { 'NOT READY' }
                    elseif ($listeners.ContainsKey($entry.Port)) { 'OCCUPIED' } else { 'DOWN' }
                Write-Host "$name :$($entry.Port) $state $($entry.Log)"
            }
            break
        }
        default {
            Test-DatabaseConnection
            if ($Action -eq 'restart') {
                if (!$Service) { throw 'Specify -Service for restart' }
                Stop-ServiceSet $requested
            }
            Build-Backend
            $pending = @($manifest.Keys | Where-Object { $selected.Contains($_) })
            $running = @{}
            $ready = @{}

            while ($pending.Count -or $running.Count) {
                $listeners = Get-Listeners
                $checks = @{}
                foreach ($name in @($running.Keys)) {
                    $entry = $manifest[$name]
                    $process = Get-OwnedProcess $entry
                    if (!$process) { throw "[EXIT] $name $($entry.Log)" }
                    if ($listeners[$entry.Port] -contains $process.Id) { $checks[$name] = @(Get-Probe $entry) }
                }
                foreach ($name in $checks.Keys) {
                    if (Test-Probe $manifest[$name] $checks[$name]) {
                        $process = Get-OwnedProcess $manifest[$name]
                        if (!$process) { throw "[EXIT] $name" }
                        $seconds = [int]$running[$name].Elapsed.TotalSeconds
                        Write-Host "[UP] $name :$($manifest[$name].Port) PID=$($process.Id) ${seconds}s $($manifest[$name].Log)"
                        $ready[$name] = $true
                        $running.Remove($name)
                    }
                }
                foreach ($name in $pending) {
                    $entry = $manifest[$name]
                    if ($entry.Depends | Where-Object { !$ready.ContainsKey($_) }) { continue }
                    $process = Get-OwnedProcess $entry
                    if ($process) {
                        $record = Get-Content -LiteralPath $entry.Record -Raw -Encoding UTF8 | ConvertFrom-Json
                        if ($record.Mode -ne $entry.Mode -or $listeners[$entry.Port] -notcontains $process.Id -or
                            !(Test-Probe $entry @(Get-Probe $entry))) { throw "Existing service requires restart: $name" }
                        $ready[$name] = $true
                        Write-Host "[REUSE] $name PID=$($process.Id)"
                    } else {
                        if ($listeners.ContainsKey($entry.Port)) { throw "[CONFLICT] $name :$($entry.Port)" }
                        if ($running.Count -ge $Parallel) { continue }
                        Write-Host "[START] $name :$($entry.Port)"
                        $process = Start-ServiceProcess $entry
                        $created.Add($name)
                        $running[$name] = [Diagnostics.Stopwatch]::StartNew()
                    }
                }
                $pending = @($pending | Where-Object { !$ready.ContainsKey($_) -and !$running.ContainsKey($_) })
                foreach ($name in $running.Keys) {
                    if ($running[$name].Elapsed.TotalSeconds -ge $ReadyTimeoutSeconds) {
                        $entry = $manifest[$name]
                        $stage = if ($checks.ContainsKey($name)) { "health or registration" } else { "port binding" }
                        throw "[TIMEOUT] $name :$($entry.Port) after ${ReadyTimeoutSeconds}s waiting for $stage. Logs: $($entry.Log) and $($entry.Log).stderr"
                    }
                }
                if ($running.Count) { Start-Sleep -Milliseconds 250 }
            }
        }
    }
} catch {
    if ($created.Count) {
        try { Stop-ServiceSet $created } catch { Write-Warning $_ }
    }
    throw
} finally {
    $http.Dispose()
    if ($lock) { $lock.Dispose() }
}
