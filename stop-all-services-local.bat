@echo off
echo ====================================
echo Stopping All Java Services
echo ====================================
echo.

echo Stopping all Java processes...
taskkill /F /FI "WINDOWTITLE eq Eureka Server*" 2>nul
taskkill /F /FI "WINDOWTITLE eq Auth Service*" 2>nul
taskkill /F /FI "WINDOWTITLE eq User Service*" 2>nul
taskkill /F /FI "WINDOWTITLE eq Media Service*" 2>nul
taskkill /F /FI "WINDOWTITLE eq Feed Service*" 2>nul
taskkill /F /FI "WINDOWTITLE eq API Gateway*" 2>nul
taskkill /F /FI "WINDOWTITLE eq ML Model*" 2>nul

echo.
echo All services stopped!
echo.
pause

