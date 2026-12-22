@echo off
setlocal EnableExtensions
chcp 65001 >nul
title Coffee Java - Baslat (Windows)

:: Proje ana dizinine gec (data\users.json ve target\coffee-java.jar icin)
cd /d "%~dp0.."

:: Eger JAR henuz uretilmemisse once kurulumu calistir
if exist "target\coffee-java.jar" goto :find_runtime
echo [BILGI] target\coffee-java.jar bulunamadi. Ilk kurulum baslatiliyor...
echo.
call "%~dp0kurulum.bat" --no-pause
if errorlevel 1 (
    echo [HATA] Kurulum tamamlanamadigi icin uygulama baslatilamadi.
    pause
    exit /b 1
)

:find_runtime
:: Java 21+ (javaw.exe) yolunu bul (eski Java 8 ile cakismamasi icin once JDK 21+ klasorlerini tara)
set "JAVAW_EXE="
for %%R in (
    "C:\Program Files\Eclipse Adoptium"
    "C:\Program Files\Java"
    "C:\Program Files\Microsoft"
    "C:\Program Files\Amazon Corretto"
    "C:\Program Files\Zulu"
    "C:\Program Files\BellSoft"
    "%USERPROFILE%\.jdks"
) do (
    if exist "%%~R" (
        for /d %%D in ("%%~R\*21*" "%%~R\*22*" "%%~R\*23*" "%%~R\*24*" "%%~R\*25*") do (
            if exist "%%~fD\bin\javaw.exe" set "JAVAW_EXE=%%~fD\bin\javaw.exe"
        )
    )
)

if defined JAVAW_EXE goto :launch
if not defined JAVA_HOME goto :fallback_path
if exist "%JAVA_HOME%\bin\javaw.exe" set "JAVAW_EXE=%JAVA_HOME%\bin\javaw.exe"
if defined JAVAW_EXE goto :launch

:fallback_path
set "JAVAW_EXE=javaw"

:launch
start "" "%JAVAW_EXE%" -jar "target\coffee-java.jar"
exit /b 0
