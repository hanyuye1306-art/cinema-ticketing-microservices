[CmdletBinding()]
param(
    [Parameter(Position=0, ValueFromRemainingArguments=$true)][string[]]$Service,
    [switch]$BackendOnly,
    [switch]$SkipBuild,
    [switch]$Build,
    [switch]$HystrixDemo,
    [string]$TestDatabaseUrl,
    [ValidateRange(1, 3600)][int]$ReadyTimeoutSeconds = 180,
    [ValidateRange(1, 32)][int]$Parallel = 4
)
& (Join-Path $PSScriptRoot 'manage.ps1') -Action 'start-all' @PSBoundParameters
