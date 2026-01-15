@echo off
echo ========================================
echo   Starting EcoRide GUI Application
echo ========================================
echo.

cd /d "%~dp0.."

echo Compiling Java files...
javac -encoding UTF-8 -d target -cp "lib/*" src/main/java/com/ecoride/*.java src/main/java/com/ecoride/models/*.java src/main/java/com/ecoride/utils/*.java

if %errorlevel% neq 0 (
    echo.
    echo Compilation failed!
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo Launching GUI...
echo.

java -cp "target;lib/*;src/main/resources" com.ecoride.EcoRideGUI

pause
