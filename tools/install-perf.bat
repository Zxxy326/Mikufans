@echo off
REM Wrapper so the perf install can be started by double-click or from cmd.
REM All real logic lives in install-perf.sh (single source of truth).
setlocal
set SCRIPT_DIR=%~dp0
where bash >nul 2>&1
if errorlevel 1 (
    echo bash not found. Run tools\install-perf.sh from Git Bash instead.
    pause
    exit /b 1
)
bash "%SCRIPT_DIR%install-perf.sh" %*
echo.
pause
