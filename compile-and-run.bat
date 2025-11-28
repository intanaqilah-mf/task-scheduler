@echo off
echo ========================================
echo  Advanced Task Scheduler - Build Script
echo ========================================
echo.

echo [1/3] Creating output directory...
if not exist "out" mkdir out

echo [2/3] Compiling Java files...
dir /s /B src\main\java\*.java > sources.txt
javac -d out @sources.txt
del sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [3/3] Compilation successful!
echo.
echo ========================================
echo  Running demonstration...
echo ========================================
echo.

java -cp out com.scheduler.demo.SchedulerDemo

echo.
echo ========================================
echo  Demo completed!
echo ========================================
pause
