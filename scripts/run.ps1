# EcoRide Car Rental System - PowerShell Run Script
# For Windows PowerShell

Write-Host "========================================"  -ForegroundColor Cyan
Write-Host "EcoRide Car Rental System - JAVA" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if bin directory exists
if (!(Test-Path "bin\com\ecoride")) {
    Write-Host "[Step 1] Compiling Java files..." -ForegroundColor Yellow
    
    $javaFiles = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
    javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar" -d bin -sourcepath "src\main\java" $javaFiles
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Compilation failed!" -ForegroundColor Red
        Read-Host "Press Enter to exit"
        exit 1
    }
    
    Write-Host "[Step 2] Copying resources..." -ForegroundColor Yellow
    Copy-Item "src\main\resources\*" -Destination "bin\" -Force
    Write-Host ""
}

Write-Host "[Ready] All files compiled successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "Choose an option:" -ForegroundColor White
Write-Host "1. Run OOP Demonstration" -ForegroundColor White
Write-Host "2. Run Main Application" -ForegroundColor White
Write-Host "3. Recompile all files" -ForegroundColor White
Write-Host "4. Exit" -ForegroundColor White
Write-Host ""

$choice = Read-Host "Enter your choice (1-4)"

switch ($choice) {
    "1" {
        Write-Host ""
        Write-Host "Running OOP Demonstration..." -ForegroundColor Cyan
        Write-Host "========================================" -ForegroundColor Cyan
        java -cp "bin;lib\mysql-connector-j-8.0.33.jar" com.ecoride.OOPDemonstration
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Read-Host "Press Enter to exit"
    }
    "2" {
        Write-Host ""
        Write-Host "Running Main Application..." -ForegroundColor Cyan
        Write-Host "========================================" -ForegroundColor Cyan
        java -cp "bin;lib\mysql-connector-j-8.0.33.jar" com.ecoride.EcoRideApplication
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Read-Host "Press Enter to exit"
    }
    "3" {
        Write-Host ""
        Write-Host "Recompiling all files..." -ForegroundColor Yellow
        
        if (Test-Path "bin") {
            Remove-Item -Path "bin" -Recurse -Force
        }
        New-Item -ItemType Directory -Path "bin" | Out-Null
        
        $javaFiles = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
        javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar" -d bin -sourcepath "src\main\java" $javaFiles
        Copy-Item "src\main\resources\*" -Destination "bin\" -Force
        
        Write-Host "Done!" -ForegroundColor Green
        Read-Host "Press Enter to exit"
    }
    "4" {
        exit 0
    }
    default {
        Write-Host "Invalid choice!" -ForegroundColor Red
        Read-Host "Press Enter to exit"
        exit 1
    }
}
