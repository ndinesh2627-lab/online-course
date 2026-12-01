@echo off
REM Builds the war and deploys it to your local Tomcat. Run it from the VS Code terminal:  .\deploy.bat
REM 1) Edit the three values below once.
set CATALINA_HOME=C:\tomcat\apache-tomcat-10.1.62
set DB_USER=termly
set DB_PASS=Termly2026Pass

if not exist "%CATALINA_HOME%\bin\startup.bat" (
  echo.
  echo Tomcat was NOT found at %CATALINA_HOME%
  echo Change the CATALINA_HOME line at the top of this file to your real Tomcat folder, save, and run again.
  exit /b 1
)

REM If Maven (mvn) is not installed, borrow the one that comes with NetBeans 23.
where mvn >nul 2>&1
if errorlevel 1 set "PATH=%PATH%.\deploy;C:\Program Files\NetBeans-23\netbeans\java\maven\bin"
where mvn >nul 2>&1
if errorlevel 1 (echo Maven not found. Install Maven or fix the NetBeans path in this file. & exit /b 1)

call mvn -q clean package
if errorlevel 1 (echo Build failed - read the errors above. & exit /b 1)

call "%CATALINA_HOME%\bin\shutdown.bat" >nul 2>&1
timeout /t 4 /nobreak >nul
if exist "%CATALINA_HOME%\webapps\termly" rmdir /s /q "%CATALINA_HOME%\webapps\termly"
copy /y target\termly.war "%CATALINA_HOME%\webapps\termly.war" >nul
call "%CATALINA_HOME%\bin\startup.bat"
echo.
echo Started. Open http://localhost:8080/termly/ in your browser (wait about 10 seconds).