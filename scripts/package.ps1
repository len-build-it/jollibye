$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

if (-not $env:JAVA_HOME) {
    $machineHome = [Environment]::GetEnvironmentVariable("JAVA_HOME", "Machine")
    if ($machineHome) { $env:JAVA_HOME = $machineHome }
}
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\javac.exe"))) {
    $env:Path = (Join-Path $env:JAVA_HOME "bin") + ";" + $env:Path
}

$stageDir = Join-Path $root "out\jar-staging"
$jarPath = Join-Path $root "out\jollibye.jar"

if (Test-Path $stageDir) { Remove-Item -Recurse -Force $stageDir }
if (Test-Path $jarPath) { Remove-Item -Force $jarPath }
New-Item -ItemType Directory -Force -Path $stageDir | Out-Null

$sources = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -d $stageDir $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if (Test-Path "src\main\resources") {
    Copy-Item -Path "src\main\resources\*" -Destination $stageDir -Recurse -Force
}

& jar --create --file $jarPath --main-class jollibye.Launcher -C $stageDir .
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Output "[PASS] Packaged $jarPath"
exit 0
