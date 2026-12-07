$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$OutDir = Join-Path $ProjectRoot "out"

if (Test-Path $OutDir) {
    Remove-Item -Recurse -Force $OutDir
}
New-Item -ItemType Directory -Path $OutDir | Out-Null

$JavaFiles = Get-ChildItem -Path (Join-Path $ProjectRoot "src\main\java") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }

Write-Host "Compiling $($JavaFiles.Count) Java MVC source files..."
& javac -d $OutDir $JavaFiles
if ($LASTEXITCODE -ne 0) {
    throw "Java compilation failed."
}

$ResourcesSrc = Join-Path $ProjectRoot "src\main\resources"
if (Test-Path $ResourcesSrc) {
    Copy-Item -Path "$ResourcesSrc\*" -Destination $OutDir -Recurse -Force
}

Write-Host "Build completed successfully into $OutDir"
