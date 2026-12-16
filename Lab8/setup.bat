@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0setup-gradle.ps1"
if errorlevel 1 (
    echo Setup failed. Check your internet connection.
    pause
    exit /b 1
)
echo Setup complete. Run gradlew.bat assembleDebug.
pause
