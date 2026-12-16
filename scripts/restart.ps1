# 按依赖顺序停止并重新启动所选服务。此文件将原参数交给同目录的 manage 入口。
[CmdletBinding()]
param(
    [Parameter(Position=0, ValueFromRemainingArguments=$true)][string[]]$Service,
    [switch]$BackendOnly,
    [switch]$SkipBuild,
    [switch]$Build,
    [switch]$HystrixDemo,
    # 可指定测试库的 JDBC 地址；Parallel 控制并发启动数。
    [string]$TestDatabaseUrl,
    [ValidateRange(1, 3600)][int]$ReadyTimeoutSeconds = 180,
    [ValidateRange(1, 32)][int]$Parallel = 4
)
& (Join-Path $PSScriptRoot 'manage.ps1') -Action 'restart' @PSBoundParameters
