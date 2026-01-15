@echo off
REM EcoRide Car Rental System - Compile and Run Script
REM For Windows Command Prompt

echo ========================================
echo EcoRide Car Rental System - JAVA
echo ========================================
echo.

REM Check if compiled
if not exist "bin\com\ecoride\*.class" (
    echo [Step 1] Compiling Java files...
    javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar" -d bin -sourcepath "src\main\java" src\main\java\com\ecoride\*.java src\main\java\com\ecoride\models\*.java src\main\java\com\ecoride\utils\*.java
    
    if errorlevel 1 (
        echo ERROR: Compilation failed!
        pause
        exit /b 1
    )
    
    echo [Step 2] Copying resources...
    copy /Y "src\main\resources\*" "bin\" >nul
    echo.
)

echo [Ready] All files compiled successfully!
echo.
echo Choose an option:
echo 1. Run OOP Demonstration
echo 2. Run Main Application
echo 3. Recompile all files
echo 4. Exit
echo.

set /p choice="Enter your choice (1-4): "

if "%choice%"=="1" goto demo
if "%choice%"=="2" goto app
if "%choice%"=="3" goto compile
if "%choice%"=="4" exit /b 0

echo Invalid choice!
pause
exit /b 1

:demo
echo.
echo Running OOP Demonstration...
echo ========================================
java -cp "bin;lib\mysql-connector-j-8.0.33.jar" com.ecoride.OOPDemonstration
echo.
echo ========================================
pause
exit /b 0

:app
echo.
echo Running Main Application...
echo ========================================
java -cp "bin;lib\mysql-connector-j-8.0.33.jar" com.ecoride.EcoRideApplication
echo.
echo ========================================
pause
exit /b 0

:compile
echo.
echo Recompiling all files...
rd /s /q bin 2>nul
mkdir bin
javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar" -d bin -sourcepath "src\main\java" src\main\java\com\ecoride\*.java src\main\java\com\ecoride\models\*.java src\main\java\com\ecoride\utils\*.java
copy /Y "src\main\resources\*" "bin\" >nul
echo Done!
pause
goto :eof
