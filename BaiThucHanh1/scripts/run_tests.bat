@echo off
setlocal
REM ============================================================================
REM Java Card E2E APDU Test Runner Batch Script
REM Executes master or project-specific test scripts via test_runner.py
REM ============================================================================

set SCRIPT_DIR=%~dp0

if "%~1"=="" (
    python "%SCRIPT_DIR%test_runner.py" --verify "%SCRIPT_DIR%all_tests.scr"
) else (
    python "%SCRIPT_DIR%test_runner.py" --verify %*
)

exit /b %ERRORLEVEL%
