param(
    [string]$JarPath = "",
    [string]$WorkingDir = ""
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

if (-not $env:JAVA_HOME) {
    $machineHome = [Environment]::GetEnvironmentVariable("JAVA_HOME", "Machine")
    if ($machineHome) { $env:JAVA_HOME = $machineHome }
}
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
    $env:Path = (Join-Path $env:JAVA_HOME "bin") + ";" + $env:Path
}

$javaExe = (Get-Command java).Source
$stdoutLog = Join-Path $root "out\smoke-stdout.log"
$stderrLog = Join-Path $root "out\smoke-stderr.log"
New-Item -ItemType Directory -Force -Path (Join-Path $root "out") | Out-Null
if (Test-Path $stdoutLog) { Remove-Item -Force $stdoutLog }
if (Test-Path $stderrLog) { Remove-Item -Force $stderrLog }

if ($JarPath -ne "") {
    $argList = @("-jar", $JarPath)
    $cwd = if ($WorkingDir -ne "") { $WorkingDir } else { Split-Path -Parent $JarPath }
} else {
    $outDir = Join-Path $root "out\app"
    if (Test-Path $outDir) { Remove-Item -Recurse -Force $outDir }
    New-Item -ItemType Directory -Force -Path $outDir | Out-Null

    $sources = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
    & javac -encoding UTF-8 -d $outDir $sources
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    if (Test-Path "src\main\resources") {
        Copy-Item -Path "src\main\resources\*" -Destination $outDir -Recurse -Force
    }
    $argList = @("-cp", $outDir, "jollibye.Launcher")
    $cwd = $root
}

$proc = Start-Process -FilePath $javaExe -ArgumentList $argList -WorkingDirectory $cwd -RedirectStandardOutput $stdoutLog -RedirectStandardError $stderrLog -PassThru
Start-Sleep -Seconds 10

$failed = $false
if ($proc.HasExited) {
    Write-Error "App exited early with code $($proc.ExitCode)."
    $failed = $true
} else {
    try {
        Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue
        Wait-Process -Id $proc.Id -Timeout 5 -ErrorAction SilentlyContinue
    } catch {}
}

$errText = if (Test-Path $stderrLog) { Get-Content -Raw $stderrLog } else { "" }
if ($errText -and ($errText -match "Exception|Error:|SEVERE")) {
    Write-Error "App printed errors to stderr:`n$errText"
    $failed = $true
}

if ($failed) { exit 1 }
Write-Output "[PASS] Smoke check: Jollibye stayed running for 10 seconds with no stderr exceptions."
exit 0
