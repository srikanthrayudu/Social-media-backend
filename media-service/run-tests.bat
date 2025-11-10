@echo off
REM Media Service Test Runner
REM Runs all tests for the media-service

echo ========================================
echo Media Service - Test Runner
echo ========================================
echo.

cd /d "%~dp0"

echo Running all tests...
echo.

call mvnw clean test

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo ✓ All tests passed successfully!
    echo ========================================
    echo.
    echo To view coverage report:
    echo   mvnw jacoco:report
    echo   Then open: target\site\jacoco\index.html
    echo.
) else (
    echo.
    echo ========================================
    echo ✗ Some tests failed!
    echo ========================================
    echo.
    echo Check the output above for details.
    echo.
)

pause

