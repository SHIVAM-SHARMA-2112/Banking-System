 @echo off
  cd /d "C:\Users\accer\OneDrive\Desktop\Banking System"

  echo ========================================
  echo BUILDING AND DEPLOYING BANKING SYSTEM
  echo ========================================

  REM Stop Tomcat first
  echo Stopping Tomcat...
  "C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\shutdown.bat" 2>nul
  timeout /t 3 /nobreak >nul

  REM Clean Tomcat cache (IMPORTANT - fixes JSP compilation errors)
  echo Cleaning Tomcat cache...
  if exist "C:\Program Files\Apache Software Foundation\Tomcat 9.0\work" (
      rmdir /S /Q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\work"
      echo   Work directory cleaned
  )
  if exist "C:\Program Files\Apache Software Foundation\Tomcat 9.0\temp" (
      rmdir /S /Q "C:\Program Files\Apache Software Foundation\Tomcat 9.0\temp"
      echo   Temp directory cleaned
  )

  REM Clean old classes
  rmdir /S /Q web\WEB-INF\classes 2>nul
  mkdir web\WEB-INF\classes

  REM Copy config and libs
  echo Copying configuration...
  copy config\config.properties web\WEB-INF\classes\config\ 2>nul
  mkdir web\WEB-INF\lib 2>nul
  copy lib\*.jar web\WEB-INF\lib\ 2>nul

  REM Compile ALL Java files
  echo Compiling Java sources...
  set CLASSPATH=lib/*;web/WEB-INF/lib/*
  for /R src %%f in (*.java) do (
      echo   Compiling %%~nxf...
      javac -cp "%CLASSPATH%" -d web\WEB-INF\classes "%%f"
      if errorlevel 1 (
          echo ERROR compiling %%~nxf
          pause
          exit /b 1
      )
  )

  echo.
  echo Build successful!
  echo.

  REM Deploy to Tomcat
  echo Deploying to Tomcat...
  xcopy /E /I /Y "web" "C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps\banking\"

  if errorlevel 1 (
      echo Deployment failed - check permissions (run as Administrator?)
      pause
      exit /b 1
  )

  echo Restarting Tomcat...
  "C:\Program Files\Apache Software Foundation\Tomcat 9.0\bin\startup.bat"

  echo.
  echo ========================================
  echo DEPLOYMENT COMPLETE
  echo ========================================
  echo Open: http://localhost:8080/banking/
  echo Admin: admin / admin123
  echo.
  echo Check Tomcat console for DEBUG messages.
  echo ========================================
  pause