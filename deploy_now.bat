@echo off
echo Deploying to Tomcat...
xcopy /E /I /Y "web" "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\banking\"
if errorlevel 1 (
    echo Deployment failed - check permissions
    pause
    exit /b 1
)
echo Restarting Tomcat...
"C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\shutdown.bat"
timeout /t 5 /nobreak >nul
"C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\startup.bat"
echo Deployment complete!
pause
