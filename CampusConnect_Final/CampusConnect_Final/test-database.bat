@echo off
cd /d "%~dp0"
call setup-driver.bat
if errorlevel 1 exit /b 1
call build.bat
if errorlevel 1 exit /b 1
java -cp "build\classes;lib/*" campusconnect.test.DatabaseTest
exit /b %errorlevel%
