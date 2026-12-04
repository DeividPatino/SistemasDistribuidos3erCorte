@echo off
setlocal
cd /d "%~dp0"

if not exist ".environments" mkdir ".environments"

for /f "delims=" %%S in ('powershell -NoProfile -Command "$bytes = New-Object byte[] 32; $rng = [Security.Cryptography.RandomNumberGenerator]::Create(); $rng.GetBytes($bytes); $rng.Dispose(); [Convert]::ToBase64String($bytes)"') do set "JWT_SECRET=%%S"
if not defined JWT_SECRET (
  echo ERROR: No se pudo generar el secreto JWT local.
  exit /b 1
)

call mvnw.cmd --batch-mode --no-transfer-progress -DskipTests package
if errorlevel 1 exit /b %ERRORLEVEL%

java -jar "target\users-management-2.2.0.jar" --spring.profiles.active=local
