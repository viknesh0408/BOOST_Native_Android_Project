$ErrorActionPreference = "Stop"

Write-Host "============================================================" -ForegroundColor Cyan
Write-Host " BOOST Classic - Launching Online Multiplayer Server..." -ForegroundColor Yellow
Write-Host "============================================================" -ForegroundColor Cyan

# 1. Check if backend is already running on 8085
$backendRunning = $false
try {
    $resp = Invoke-RestMethod -Uri "http://localhost:8085/api/health" -TimeoutSec 2 -ErrorAction SilentlyContinue
    if ($resp.status -eq "UP") {
        $backendRunning = $true
        Write-Host "[OK] Backend is already running on port 8085." -ForegroundColor Green
    }
} catch {
    $backendRunning = $false
}

if (-not $backendRunning) {
    Write-Host "[...] Starting Spring Boot backend on port 8085..." -ForegroundColor Cyan
    $backendProcess = Start-Process -FilePath "mvn.cmd" -ArgumentList "spring-boot:run -f backend/pom.xml" -PassThru -NoNewWindow
    
    # Wait for backend to be ready
    $retries = 30
    while ($retries -gt 0) {
        Start-Sleep -Seconds 2
        try {
            $resp = Invoke-RestMethod -Uri "http://localhost:8085/api/health" -TimeoutSec 2 -ErrorAction SilentlyContinue
            if ($resp.status -eq "UP") {
                Write-Host "[OK] Backend started and healthy!" -ForegroundColor Green
                break
            }
        } catch {}
        $retries--
        Write-Host "." -NoNewline
    }
    Write-Host ""
}

# 2. Ensure cloudflared exists
$toolDir = Join-Path $PSScriptRoot "tools"
$cloudflared = Join-Path $toolDir "cloudflared.exe"

if (-not (Test-Path $cloudflared)) {
    Write-Host "[...] Downloading Cloudflare Tunnel binary..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force -Path $toolDir | Out-Null
    curl.exe -L "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-windows-amd64.exe" -o $cloudflared
}

# 3. Start Cloudflare Tunnel and capture the public URL
Write-Host "[...] Establishing secure public tunnel to the internet..." -ForegroundColor Cyan
$logFile = Join-Path $env:TEMP "cloudflared-boost.log"
if (Test-Path $logFile) { Remove-Item $logFile -Force }

$psi = New-Object System.Diagnostics.ProcessStartInfo
$psi.FileName = $cloudflared
$psi.Arguments = "tunnel --url http://localhost:8085"
$psi.RedirectStandardError = $true
$psi.RedirectStandardOutput = $true
$psi.UseShellExecute = $false
$tunnelProcess = [System.Diagnostics.Process]::Start($psi)

$publicUrl = $null
$startTime = Get-Date

while (($null -eq $publicUrl) -and ((Get-Date) - $startTime).TotalSeconds -lt 25) {
    Start-Sleep -Milliseconds 500
    while (-not $tunnelProcess.StandardError.EndOfStream) {
        $line = $tunnelProcess.StandardError.ReadLine()
        Add-Content -Path $logFile -Value $line
        if ($line -match "(https://[a-zA-Z0-9-]+\.trycloudflare\.com)") {
            $publicUrl = $matches[1]
            break
        }
    }
}

if ($publicUrl) {
    try { Set-Clipboard -Value $publicUrl } catch {}
    Write-Host ""
    Write-Host "========================================================================" -ForegroundColor Green
    Write-Host "  ONLINE MULTIPLAYER IS LIVE! (NO SAME WI-FI NEEDED)                    " -ForegroundColor Yellow
    Write-Host "========================================================================" -ForegroundColor Green
    Write-Host "  Public Server URL: $publicUrl" -ForegroundColor Cyan
    Write-Host "  [COPIED TO CLIPBOARD AUTOMATICALLY]" -ForegroundColor White
    Write-Host ""
    Write-Host "  Instructions:" -ForegroundColor Yellow
    Write-Host "  1. Open BOOST Classic app on any phone (4G/5G/any Wi-Fi)." -ForegroundColor White
    Write-Host "  2. Go to 'Online Multiplayer' -> tap 'SERVER' -> Paste this URL." -ForegroundColor White
    Write-Host "  3. Create or join rooms and play with anyone in the world!" -ForegroundColor White
    Write-Host "========================================================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Press Ctrl+C to stop the online tunnel." -ForegroundColor DarkGray
    $tunnelProcess.WaitForExit()
} else {
    Write-Host "[ERROR] Could not extract Cloudflare tunnel URL within 25 seconds." -ForegroundColor Red
    Write-Host "Check log at: $logFile" -ForegroundColor Yellow
}
