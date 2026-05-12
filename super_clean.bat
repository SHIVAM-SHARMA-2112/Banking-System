@echo off
echo ========================================
echo   SUPER CLEAN & DEPLOY SCRIPT
echo ========================================
echo.

REM Check if running as administrator
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo [ERROR] This script must run as Administrator!
    echo Please right-click and select "Run as administrator"
    pause
    exit /b 1
)

echo [1/5] Stopping Tomcat...
cd "C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin"
call shutdown.bat
timeout /t 5 /nobreak >nul

echo [2/5] Deleting Tomcat work directory...
if exist "C:\Program Files\Apache Software Foundation\Tomcat 9.0\work" (
    rmdir /s /q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\work"
    echo   Work directory deleted
) else (
    echo   Work directory not found
)

echo [3/5] Deleting Tomcat temp directory...
if exist "C:\Program Files\Apache Software Foundation\Tomcat 9.0\temp" (
    rmdir /s /q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\temp"
    echo   Temp directory deleted
) else (
    echo   Temp directory not found
)

echo [4/5] Cleaning project classes...
cd /d "C:\Users\accer\OneDrive\Desktop\Banking System"
if exist "web\WEB-INF\classes\*" (
    del /q /s "web\WEB-INF\classes\*" 2>nul
    echo   Project classes cleaned
)

echo [5/5] Deploying application...
call deploy.bat

echo.
echo ========================================
echo   DEPLOYMENT COMPLETE!
echo ========================================
echo.
echo Please wait 10 seconds for Tomcat to fully start...
timeout /t 10 /nobreak >nul

REM Test if Tomcat is responding
echo Testing connection...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8080/banking/' -UseBasicParsing -Timeoutout 5; Write-Host 'SUCCESS: Tomcat is running!' } catch { Write-Host 'WARNING: Tomcat may still be starting...' }"
echo.
echo Open your browser: http://localhost:8080/banking/
echo.
pause
