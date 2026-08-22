@echo off
REM One-click compile and run for the University Course Registration System.
REM Requires: JDK on PATH, MySQL Server running with sql/database.sql + sql/sample_data.sql loaded.

setlocal
cd /d "%~dp0"

set CP="out;lib\mysql-connector-j-26.7.0.jar;lib\flatlaf-3.5.4.jar"

echo Cleaning previous build...
if exist out rmdir /s /q out
mkdir out

echo Compiling...
dir /s /b src\*.java > out\sources.txt
javac -encoding UTF-8 -cp %CP% -d out @out\sources.txt
if errorlevel 1 (
    echo.
    echo Compilation FAILED. Fix the errors above and try again.
    pause
    exit /b 1
)

echo Starting application...
java --enable-native-access=ALL-UNNAMED -cp %CP% app.Main
if errorlevel 1 pause
