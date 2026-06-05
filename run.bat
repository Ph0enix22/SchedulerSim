@echo off
echo ================================================
echo     SchedulerSim - CPU Scheduling Simulator
echo ================================================

:: JDK
where java >nul 2>&1
IF %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java not found. Install JDK 17+ from https://adoptium.net
    pause
    exit /b 1
)

:: Maven
where mvn >nul 2>&1
IF %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven not found. Install from https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

:: Build
echo Running SchedulerSim...
mvn -q javafx:run
pause