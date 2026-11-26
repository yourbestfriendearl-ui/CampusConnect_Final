@echo off
cd /d "%~dp0"
call build.bat
if errorlevel 1 exit /b 1
java -cp build\classes campusconnect.test.ServiceTest
if errorlevel 1 exit /b 1
java -cp build\classes campusconnect.test.RegressionTest
exit /b %errorlevel%
