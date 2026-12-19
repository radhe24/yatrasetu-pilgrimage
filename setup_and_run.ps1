<#
.SYNOPSIS
One-command setup, automated test verification, and optional launch for Pilgrim (Mobile + CCTV Console).
.EXAMPLE
.\setup_and_run.ps1
.\setup_and_run.ps1 -VerifyOnly
.\setup_and_run.ps1 -SkipMobileBuild
#>
param(
    [switch]$VerifyOnly,
    [switch]$SkipMobileBuild,
    [switch]$SkipInstall
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$MobileDir = Join-Path $RepoRoot "mobile"
$CctvDir = Join-Path $RepoRoot "cctv"
$PythonDir = Join-Path $CctvDir "python"
$ElectronDir = Join-Path $CctvDir "electron"

Write-Host "=== Pilgrim One-Command Setup & Verification ===" -ForegroundColor Cyan

if (-not $SkipInstall) {
    Write-Host "`n[1/5] Installing Python dependencies..." -ForegroundColor Yellow
    python -m pip install -r (Join-Path $PythonDir "requirements.txt") --quiet

    Write-Host "[2/5] Installing Electron / Node dependencies..." -ForegroundColor Yellow
    Push-Location $ElectronDir
    try {
        npm install --no-audit --no-fund
    } finally {
        Pop-Location
    }
}

Write-Host "`n[3/5] Running CCTV Python automated tests..." -ForegroundColor Yellow
python -m unittest discover -s $PythonDir -p "test_*.py" -v
if ($LASTEXITCODE -ne 0) { throw "Python unit tests failed." }

Write-Host "`n[4/5] Building CCTV Electron frontend bundle..." -ForegroundColor Yellow
Push-Location $ElectronDir
try {
    npm run build
    if ($LASTEXITCODE -ne 0) { throw "Electron Vite build failed." }
} finally {
    Pop-Location
}

if (-not $SkipMobileBuild) {
    Write-Host "`n[5/5] Running Android unit tests & building debug APK..." -ForegroundColor Yellow
    Push-Location $MobileDir
    try {
        .\gradlew.bat app:testDebugUnitTest app:assembleDebug --console=plain
        if ($LASTEXITCODE -ne 0) { throw "Android Gradle tests/build failed." }
    } finally {
        Pop-Location
    }
}

Write-Host "`nAll checks passed successfully!" -ForegroundColor Green

if (-not $VerifyOnly) {
    Write-Host "Launching CCTV Temple Admin Console..." -ForegroundColor Cyan
    Push-Location $ElectronDir
    try {
        npm run dev
    } finally {
        Pop-Location
    }
}
