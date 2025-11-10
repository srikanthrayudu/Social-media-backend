@echo off
REM Comprehensive Project Cleanup Script
echo ========================================
echo Project Cleanup - Removing Unnecessary Files
echo ========================================
echo.

REM Clean Maven target directories
echo [1/5] Cleaning Maven target directories...
for /d /r %%d in (target) do @if exist "%%d" (
    echo Removing: %%d
    rd /s /q "%%d" 2>nul
)

REM Clean Python __pycache__ directories (not in .venv)
echo.
echo [2/5] Cleaning Python __pycache__ directories...
for /d /r %%d in (__pycache__) do @if exist "%%d" (
    echo %%d | findstr /i ".venv" >nul
    if errorlevel 1 (
        echo Removing: %%d
        rd /s /q "%%d" 2>nul
    )
)

REM Clean Python .pyc files
echo.
echo [3/5] Cleaning Python .pyc files...
del /s /q *.pyc 2>nul

REM Clean IDE files (optional - uncomment if needed)
REM echo.
REM echo [4/5] Cleaning IDE files...
REM if exist ".idea\workspace.xml" del /q ".idea\workspace.xml" 2>nul
REM if exist "*.iml" del /q "*.iml" 2>nul

REM Clean log files
echo.
echo [4/5] Cleaning log files...
del /s /q *.log 2>nul

REM Clean temporary files
echo.
echo [5/5] Cleaning temporary files...
del /s /q *.tmp 2>nul
del /s /q *.bak 2>nul
del /s /q *~ 2>nul

echo.
echo ========================================
echo Cleanup Complete!
echo ========================================
echo.
echo Removed:
echo - All Maven target/ directories
echo - All Python __pycache__/ directories (except in .venv)
echo - All .pyc files
echo - All .log files
echo - All temporary files (.tmp, .bak, ~)
echo.
echo Your project is now clean!
pause

