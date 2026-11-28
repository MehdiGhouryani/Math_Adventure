@echo off
setlocal
set VERSION=9.7.0
set EXPECTED_SHA256=84fbba45c7f4c64abc77460e1c00f541e9f960e3c7ed2538f1ede19eacd873ae
if "%GRADLE_USER_HOME%"=="" set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set CACHE_DIR=%GRADLE_USER_HOME%\wrapper\dists\math-adventure-gradle\%VERSION%
set GRADLE_HOME=%CACHE_DIR%\gradle-%VERSION%
set GRADLE_BIN=%GRADLE_HOME%\bin\gradle.bat
if exist "%GRADLE_BIN%" goto runGradle
if not exist "%CACHE_DIR%" mkdir "%CACHE_DIR%"
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $url='https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip'; $zip=Join-Path '%CACHE_DIR%' 'gradle.zip'; Invoke-WebRequest -Uri $url -OutFile $zip; $hash=(Get-FileHash $zip -Algorithm SHA256).Hash.ToLower(); if ($hash -ne '%EXPECTED_SHA256%') { throw ('Gradle distribution checksum mismatch: ' + $hash) }; $target=Join-Path '%CACHE_DIR%' 'gradle-%VERSION%'; if (Test-Path $target) { Remove-Item $target -Recurse -Force }; Expand-Archive -Path $zip -DestinationPath '%CACHE_DIR%' -Force; Remove-Item $zip"
if errorlevel 1 exit /b %errorlevel%
:runGradle
pushd "%~dp0"
call "%GRADLE_BIN%" %*
set EXIT_CODE=%errorlevel%
popd
exit /b %EXIT_CODE%
