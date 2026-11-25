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

$outDir = Join-Path $root "out\checks"
if (Test-Path $outDir) { Remove-Item -Recurse -Force $outDir }
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$sources = @()
$sources += Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
$sources += Get-ChildItem -Path "src\test\java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

& javac -encoding UTF-8 -d $outDir $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if (Test-Path "src\main\resources") {
    Copy-Item -Path "src\main\resources\*" -Destination $outDir -Recurse -Force
}

& java -cp $outDir jollibye.checks.ResponsiveLayoutTest
exit $LASTEXITCODE
