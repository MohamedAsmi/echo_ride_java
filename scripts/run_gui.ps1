# PowerShell script to run EcoRide GUI
Write-Host "========================================"
Write-Host "  Starting EcoRide GUI Application"
Write-Host "========================================"
Write-Host ""

Set-Location "$PSScriptRoot\.."

Write-Host "Compiling Java files..."
javac -encoding UTF-8 -d target -cp "lib/*" src/main/java/com/ecoride/*.java src/main/java/com/ecoride/models/*.java src/main/java/com/ecoride/utils/*.java

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "Compilation failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "Compilation successful!" -ForegroundColor Green
Write-Host "Launching GUI..."
Write-Host ""

java -cp "target;lib/*;src/main/resources" com.ecoride.EcoRideGUI

Read-Host "Press Enter to exit"
