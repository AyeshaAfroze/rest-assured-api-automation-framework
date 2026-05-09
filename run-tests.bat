@echo off
where gradle >nul 2>nul
if %ERRORLEVEL% neq 0 (
  echo Gradle is not installed. Install Gradle 8+ or 9+, then run: gradle clean test
  exit /b 1
)
gradle clean test
