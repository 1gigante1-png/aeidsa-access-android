@echo off
set VERSION=8.7
set BASE=%USERPROFILE%\.gradle\aeidsa-wrapper\gradle-%VERSION%
if not exist "%BASE%\bin\gradle.bat" (
  if not exist "%USERPROFILE%\.gradle\aeidsa-wrapper" mkdir "%USERPROFILE%\.gradle\aeidsa-wrapper"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip -OutFile $env:USERPROFILE\.gradle\aeidsa-wrapper\gradle.zip; Expand-Archive -Force $env:USERPROFILE\.gradle\aeidsa-wrapper\gradle.zip $env:USERPROFILE\.gradle\aeidsa-wrapper"
)
call "%BASE%\bin\gradle.bat" %*
