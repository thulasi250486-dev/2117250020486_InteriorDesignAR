param(
    [int]$Port = 8080
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$OutDir = Join-Path $ProjectRoot "out"

& (Join-Path $ProjectRoot "build.ps1")

Write-Host "Starting SpatiaAR Java MVC Server on http://localhost:$Port ..."
& java -cp $OutDir com.arinterior.Main --port=$Port
