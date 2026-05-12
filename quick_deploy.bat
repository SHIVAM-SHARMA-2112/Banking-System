@echo off
cd /d "C:\Users\accer\OneDrive\Desktop\Banking System"

echo ========================================
echo QUICK DEPLOY - BANKING SYSTEM
echo ========================================
echo.

REM Check if running as Administrator
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo ERROR: This script must be run as Administrator!
    echo Right-click this file -> "Run as administrator"
    pause
    exit /b 1
)

echo Stopping Tomcat...
"C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\shutdown.bat" 2>nul
timeout /t 3 /nobreak >nul

echo Cleaning Tomcat work and temp...
if exist "C:\Program Files\Apache Software Foundation\Tomcat 9.0\work" (
    rmdir /S /Q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\work"
)
if exist "C:\Program Files\Apache Software Foundation\Tomcat 9.0\temp" (
    rmdir /S /Q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\temp"
)

echo Removing old deployment...
rmdir /S /Q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\banking" 2>nul

echo Copying new webapp...
xcopy /E /I /Y "web" "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\banking\"

if errorlevel 1 (
    echo ERROR: Copy failed! Check permissions.
    pause
    exit /b 1
)

echo.
echo Verifying deployment...
if exist "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\banking\WEB-INF\classes\controller\TransferController.class" (
    echo TransferController.class is present
) else (
    echo ERROR: TransferController.class NOT found in deployed location!
    pause
    exit /b 1
)

echo Starting Tomcat...
"C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\startup.bat"

echo.
echo ========================================
echo DEPLOYMENT SUCCESSFUL!
echo ========================================
echo Open: http://localhost:8080/banking/
echo.
echo Check the transfer card in user panel.
echo If 404 persists, check Tomcat logs in:
echo   C:\Program Files\Apache Software Foundation\Tomcat 9.0\logs\
echo ========================================
pause
