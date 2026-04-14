@echo off
title Puzzle Arena - Build & Run
color 0B

echo ================================================
echo   PUZZLE ARENA - Build Script
echo ================================================
echo.

:: Check Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java not found! Install JDK 11+ and add to PATH.
    pause & exit /b 1
)

:: Check for MySQL connector
if not exist "lib\mysql-connector-j-8.0.33.jar" (
    echo [WARNING] MySQL connector not found in lib\
    echo Download from: https://dev.mysql.com/downloads/connector/j/
    echo Place JAR in the lib\ folder, then re-run this script.
    echo.
    echo [INFO] Running without database (demo mode)...
    set CP=src
) else (
    set CP=src;lib\mysql-connector-j-8.0.33.jar
)

:: Create output dir
if not exist "out" mkdir out

echo [1/3] Compiling Java sources...
javac -cp "%CP%" -d out -sourcepath src src\Code\Main.java 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed. Check errors above.
    pause & exit /b 1
)

echo [2/3] Compilation successful!
echo.

echo [3/3] Launching Puzzle Arena...
if not exist "lib\mysql-connector-j-8.0.33.jar" (
    java -cp "out" Code.Main
) else (
    java -cp "out;lib\mysql-connector-j-8.0.33.jar" Code.Main
)

pause
