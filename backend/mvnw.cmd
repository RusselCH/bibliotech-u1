@echo off
rem Wrapper simple de Maven para BiblioTech: descarga Maven 3.9.11 la primera vez y lo reutiliza.
setlocal
set "MVN_VERSION=3.9.11"
set "MVN_DIR=%USERPROFILE%\.m2\wrapper\apache-maven-%MVN_VERSION%"
if not exist "%MVN_DIR%\bin\mvn.cmd" (
  echo Descargando Maven %MVN_VERSION% ...
  powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$ErrorActionPreference='Stop'; [Net.ServicePointManager]::SecurityProtocol='Tls12';" ^
    "$zip=Join-Path $env:TEMP 'maven-%MVN_VERSION%.zip';" ^
    "Invoke-WebRequest -UseBasicParsing 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VERSION%/apache-maven-%MVN_VERSION%-bin.zip' -OutFile $zip;" ^
    "New-Item -ItemType Directory -Force -Path '%USERPROFILE%\.m2\wrapper' | Out-Null;" ^
    "Expand-Archive -Force $zip '%USERPROFILE%\.m2\wrapper'"
  if errorlevel 1 (
    echo No se pudo descargar Maven.
    exit /b 1
  )
)
call "%MVN_DIR%\bin\mvn.cmd" %*
