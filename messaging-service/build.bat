@echo off
echo ========================================
echo Building Messaging Service (DDD)
echo ========================================
echo.

cd /d "%~dp0"

echo Cleaning previous build...
call mvnw.cmd clean

echo.
echo Compiling project...
call mvnw.cmd compile -DskipTests

echo.
echo ========================================
if %ERRORLEVEL% EQU 0 (
    echo BUILD SUCCESSFUL!
    echo The messaging-service has been compiled successfully.
    echo.
    echo Next steps:
    echo   1. Run: mvnw.cmd test              - Run unit tests
    echo   2. Run: mvnw.cmd package           - Build JAR file
    echo   3. Run: mvnw.cmd spring-boot:run   - Start the service
) else (
    echo BUILD FAILED!
    echo Please check the error messages above.
)
echo ========================================

pause

