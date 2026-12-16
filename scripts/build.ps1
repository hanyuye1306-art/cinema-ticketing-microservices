# 构建后端 Maven 模块并生成可执行 JAR。此文件将原参数交给同目录的 manage 入口。
[CmdletBinding()]
param(
    [Parameter(Position=0, ValueFromRemainingArguments=$true)][string[]]$Service,
    [switch]$BackendOnly,
    [switch]$SkipBuild,
    [switch]$Build,
    [switch]$HystrixDemo,
    [ValidateRange(1, 32)][int]$Parallel = 4
)
& (Join-Path $PSScriptRoot 'manage.ps1') -Action 'build' @PSBoundParameters
