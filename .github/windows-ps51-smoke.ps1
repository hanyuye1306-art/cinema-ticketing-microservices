$ErrorActionPreference = 'Stop'
if ($PSVersionTable.PSEdition -ne 'Desktop' -or $PSVersionTable.PSVersion.Major -ne 5 -or $PSVersionTable.PSVersion.Minor -ne 1) {
    throw "Expected Windows PowerShell 5.1, found $($PSVersionTable.PSVersion)"
}
Write-Host "Windows PowerShell $($PSVersionTable.PSVersion); Windows $([Environment]::OSVersion.Version)"
$root = (Get-Location).Path
$fixture = Join-Path $env:RUNNER_TEMP 'gouyan smoke fixture'
[void](New-Item -ItemType Directory -Path $fixture)
$mysqlServer = Get-ChildItem 'C:\Program Files\MySQL' -Filter mysqld.exe -Recurse -File | Select-Object -First 1
if (!$mysqlServer) { throw 'MySQL server was not found on the runner' }
$env:Path = "$($mysqlServer.DirectoryName);$env:Path"
$mysql = Join-Path $mysqlServer.DirectoryName 'mysql.exe'
$mysqlPort = 33306
$mysqlFlags = @('--protocol=TCP', '--host=127.0.0.1', "--port=$mysqlPort", '--user=root', '--default-character-set=utf8mb4')
$dbDir = Join-Path $fixture 'db'
$server = $null
$services = @('auth','gateway','movie-a','movie-b','bill')
$servicePorts = @(7001,7002,8181,9002,9004,9010,9011)
$occupied = @(Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object LocalPort -in ($servicePorts + $mysqlPort))
if ($occupied.Count) { throw "Expected unused smoke ports: $($occupied.LocalPort -join ', ')" }
$env:DEMO_SCHEDULE_ENABLED = 'false'
$env:SMTP_ENABLED = 'false'
$env:MYSQL_PASSWORD = ''
$env:JWT_SECRET = [Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N')
$env:GOUYAN_UPLOAD_DIRECTORY = Join-Path $fixture 'uploaded images'
$env:JDK_JAVA_OPTIONS = '-Xms32m -Xmx384m -XX:ActiveProcessorCount=2'
$base = 'http://127.0.0.1:8181'
$buildStarted = $false
$stopComplete = $false

try {
    $init = Start-Process $mysqlServer.FullName -ArgumentList "--no-defaults --initialize-insecure --datadir=`"$dbDir`"" -PassThru -Wait -NoNewWindow -RedirectStandardError (Join-Path $fixture 'mysql-init.log')
    if ($init.ExitCode) {
        Get-Content (Join-Path $fixture 'mysql-init.log') -Tail 20
        throw "MySQL initialization failed: $($init.ExitCode)"
    }
    $server = Start-Process $mysqlServer.FullName -ArgumentList "--no-defaults --datadir=`"$dbDir`" --port=$mysqlPort --bind-address=127.0.0.1 --mysqlx=OFF --console" -PassThru -NoNewWindow -RedirectStandardOutput (Join-Path $fixture 'mysql.out') -RedirectStandardError (Join-Path $fixture 'mysql.log')
    $ready = $false
    for ($attempt = 0; $attempt -lt 40; $attempt++) {
        $server.Refresh()
        if ($server.HasExited) { break }
        if (Get-NetTCPConnection -LocalPort $mysqlPort -State Listen -ErrorAction SilentlyContinue) {
            $ready = $true
            break
        }
        Start-Sleep -Seconds 1
    }
    if (!$ready) {
        Get-Content (Join-Path $fixture 'mysql.log') -Tail 25
        throw 'Isolated MySQL did not listen'
    }
    & $mysql @mysqlFlags '--execute=CREATE DATABASE movie_ci CHARACTER SET utf8mb4'
    if ($LASTEXITCODE) { throw 'Creating the isolated fixture schema failed' }
    $import = Start-Process $mysql -ArgumentList (($mysqlFlags + 'movie_ci') -join ' ') -Wait -PassThru -NoNewWindow -RedirectStandardInput (Join-Path $root 'sql2023\movie.sql')
    if ($import.ExitCode) { throw "Fixture import failed: $($import.ExitCode)" }

    $checksum = 'CHECKSUM TABLE sys_user, sys_movie, sys_session, sys_bill'
    $before = @(& $mysql @mysqlFlags '-N' movie_ci "--execute=$checksum")
    if ($LASTEXITCODE -or $before.Count -ne 4 -or ($before -match '\bNULL\b')) { throw 'Initial checksums unavailable' }

    $buildStarted = $true
    & .\scripts\start-all.ps1 -Service $services -SkipBuild -Parallel 4 -TestDatabaseUrl 'jdbc:mysql://127.0.0.1:33306/movie_ci?useSSL=false&serverTimezone=GMT%2B8'
    Write-Host '[PASS] start-all.ps1 started both Eureka and Movie instances plus Auth, Bill and Gateway'

    $login = Invoke-RestMethod -Uri "$base/sysUser/login" -Method Post -ContentType 'application/json' -Body '{"userName":"admin","password":"123456"}' -TimeoutSec 15
    if ($login.code -ne 200 -or !$login.data.token) { throw "Login failed, application code: $($login.code)" }
    $headers = @{Token = $login.data.token}
    $movies = Invoke-RestMethod -Uri "$base/sysMovie?pageNum=1&pageSize=10" -Headers $headers -TimeoutSec 15
    $movieId = $movies.data[0].movieId
    if ($movies.code -ne 200 -or !$movieId) { throw 'Movie list failed' }
    $details = Invoke-RestMethod -Uri "$base/sysMovie/$movieId" -Headers $headers -TimeoutSec 15
    $orderQuery = Invoke-RestMethod -Uri "$base/sysBill?pageNum=1&pageSize=10" -Headers $headers -TimeoutSec 15
    $feign = Invoke-RestMethod -Uri "$base/sysBill/movie/$movieId" -Headers $headers -TimeoutSec 15
    if ($details.code -ne 200 -or $details.data.movieId -ne $movieId -or $orderQuery.code -ne 200 -or $feign.code -ne 200 -or $feign.data.movieId -ne $movieId) {
        throw 'Movie detail, order query or Feign request failed'
    }
    $instances = @(
        1..4 | ForEach-Object {
            $reply = Invoke-RestMethod -Uri "$base/sysBill/ribbon/movie/$movieId" -Headers $headers -TimeoutSec 15
            if ($reply.code -ne 200 -or $reply.data.movieId -ne $movieId) { throw 'Ribbon request failed' }
            $reply.servedBy
        }
    )
    if (($instances | Sort-Object -Unique).Count -ne 2) { throw "Expected both Movie instances: $instances" }
    Write-Host "[PASS] gateway login, movie list/detail, order query, Feign and Ribbon ($instances)"

    $image = Get-ChildItem (Join-Path $root 'gouyan-cloud\gouyan-auth\src\main\resources\static\images\actor') -Filter '*.jpg' -Recurse -File | Select-Object -First 1
    $assetFolder = Join-Path $root 'gouyan-cloud\gouyan-auth\src\main\resources\static'
    $seedRoute = $image.FullName.Substring($assetFolder.Length).Replace('\','/')
    $reply = curl.exe -fsS --max-time 15 -H "Token: $($headers.Token)" -F "file=@$($image.FullName);type=image/jpeg" "$base/upload/movie"
    if ($LASTEXITCODE) { throw 'Image upload HTTP request failed' }
    $upload = $reply | ConvertFrom-Json
    if ($upload.code -ne 200 -or !$upload.data.StartsWith('/images/movie/')) { throw 'Image upload application response failed' }
    $uploadFile = Join-Path $env:GOUYAN_UPLOAD_DIRECTORY ($upload.data.Substring('/images/'.Length))
    if (!(Test-Path -LiteralPath $uploadFile -PathType Leaf)) { throw 'Image was not stored in the temporary directory' }
    $download = Join-Path $fixture 'downloaded.jpg'
    curl.exe -fsS --max-time 15 -o $download "$base$($upload.data)"
    if ($LASTEXITCODE -or (Get-FileHash $download).Hash -ne (Get-FileHash $image.FullName).Hash) { throw 'Downloaded image differs from upload' }

    $encodedPath = [Uri]::EscapeDataString([string]$upload.data)
    $delete = Invoke-RestMethod -Uri "$base/upload/delete?filePath=$encodedPath" -Headers $headers -TimeoutSec 15
    $removedStatus = curl.exe -sS --max-time 15 -o NUL -w '%{http_code}' "$base$($upload.data)"
    $seedStatus = curl.exe -sS --max-time 15 -o NUL -w '%{http_code}' "$base$seedRoute"
    if ($delete.code -ne 200 -or (Test-Path -LiteralPath $uploadFile) -or $removedStatus -ne '404' -or $seedStatus -ne '200') {
        throw 'Temporary deletion or bundled image fallback failed'
    }
    Write-Host '[PASS] temporary image uploaded, downloaded byte for byte and deleted; bundled image still returns HTTP 200'

    $after = @(& $mysql @mysqlFlags '-N' movie_ci "--execute=$checksum")
    if ($LASTEXITCODE -or (Compare-Object -ReferenceObject $before -DifferenceObject $after)) {
        throw 'Business table checksums changed'
    }
    Write-Host '[PASS] fixture user, movie, session and order table checksums unchanged'
    & .\scripts\stop-all.ps1 -Service ($services + @('eureka-peer1','eureka-peer2'))
    $stopComplete = $true
    $remaining = @(Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object LocalPort -in $servicePorts)
    if ($remaining.Count) { throw "Service port still listening: $($remaining.LocalPort -join ', ')" }
    Write-Host '[PASS] stop-all.ps1 released all seven service ports'
} catch {
    Get-ChildItem -LiteralPath (Join-Path $root '.runtime') -Filter '*.log' -ErrorAction SilentlyContinue |
        ForEach-Object { Write-Host "--- $($_.Name) ---"; Get-Content $_.FullName -Tail 22 }
    throw
} finally {
    if ($buildStarted -and !$stopComplete) {
        try { & .\scripts\stop-all.ps1 -Service ($services + @('eureka-peer1','eureka-peer2')) } catch { Write-Warning $_ }
    }
    if ($server) { Stop-Process -Id $server.Id -ErrorAction SilentlyContinue }
}
