@echo off
setlocal EnableExtensions
cd /d "%~dp0"
set "LOG=%TEMP%\bia_release_build_%RANDOM%.log"
echo [BIA SENSE] assembleRelease...
call gradlew.bat assembleRelease --stacktrace >"%LOG%" 2>&1
if errorlevel 1 (
  echo.>>"%~dp0fix.txt"
  echo ===== RELEASE BUILD FAILED %DATE% %TIME% =====>>"%~dp0fix.txt"
  type "%LOG%" >>"%~dp0fix.txt"
  echo.>>"%~dp0fix.txt"
  del "%LOG%" 2>nul
  echo Build failed. Full log appended to fix.txt
  exit /b 1
)
del "%LOG%" 2>nul
echo OK: app\build\outputs\apk\release\app-release.apk
exit /b 0
