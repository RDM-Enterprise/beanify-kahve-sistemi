@echo off
setlocal EnableExtensions
chcp 65001 >nul
title Coffee Java - Kurulum (Windows)

:: Proje ana dizinine gec (calistirma klasorunun bir ust dizini)
cd /d "%~dp0.."

echo ==================================================
echo   Coffee Java Kahve Sistemi - Kurulum (Windows)
echo ==================================================
echo Proje dizini: %CD%
echo.

:: 1) JDK 21+ kontrolu
call :find_jdk21
if defined FOUND_JAVA_HOME goto :jdk_ready

echo [BILGI] Sistemde JDK 21+ bulunamadi.
where winget >nul 2>&1
if errorlevel 1 (
    echo [HATA] Otomatik kurulum icin winget bulunamadi.
    echo Lutfen https://adoptium.net adresinden JDK 21 kurup tekrar deneyin.
    goto :fail
)

echo [BILGI] Winget ile Eclipse Temurin JDK 21 kuruluyor...
winget install --id EclipseAdoptium.Temurin.21.JDK -e --accept-package-agreements --accept-source-agreements
call :find_jdk21
if not defined FOUND_JAVA_HOME (
    echo [HATA] JDK 21 kurulumu dogrulanamadi. Yeni bir terminal acip tekrar deneyin.
    goto :fail
)

:jdk_ready
set "JAVA_HOME=%FOUND_JAVA_HOME%"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo [OK] JDK 21+ bulundu: %JAVA_HOME%

:: 2) Apache Maven kontrolu
call :find_mvn
if defined MVN_CMD goto :mvn_ready

echo [BILGI] Apache Maven bulunamadi. Resmi arsivden indiriliyor (v3.9.9)...
set "MVN_VER=3.9.9"
set "TOOLS_DIR=%USERPROFILE%\tools"
set "MVN_HOME=%TOOLS_DIR%\apache-maven-%MVN_VER%"
set "MVN_ZIP=%TEMP%\apache-maven-%MVN_VER%-bin.zip"

powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; New-Item -ItemType Directory -Force -Path '%TOOLS_DIR%' | Out-Null; Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/%MVN_VER%/binaries/apache-maven-%MVN_VER%-bin.zip' -OutFile '%MVN_ZIP%' -UseBasicParsing; Expand-Archive -Path '%MVN_ZIP%' -DestinationPath '%TOOLS_DIR%' -Force; Remove-Item -Force '%MVN_ZIP%'"

if not exist "%MVN_HOME%\bin\mvn.cmd" (
    echo [HATA] Apache Maven indirilemedi veya arsivden cikartilamadi.
    goto :fail
)
set "MVN_CMD=%MVN_HOME%\bin\mvn.cmd"

:: Kullanici PATH ve JAVA_HOME degiskenlerini kalici olarak guncelle
powershell -NoProfile -ExecutionPolicy Bypass -Command "$jh = $env:JAVA_HOME; $mb = '%MVN_HOME%\bin'; [Environment]::SetEnvironmentVariable('JAVA_HOME', $jh, 'User'); $up = [Environment]::GetEnvironmentVariable('Path', 'User'); if (-not $up) { $up = '' }; if ($up -notlike ('*' + $mb + '*')) { $up = $mb + ';' + $up }; if ($up -notlike ('*' + $jh + '\bin*')) { $up = $jh + '\bin;' + $up }; [Environment]::SetEnvironmentVariable('Path', $up.Trim(';'), 'User')"

:mvn_ready
for %%I in ("%MVN_CMD%") do set "PATH=%%~dpI;%PATH%"
echo [OK] Maven bulundu: %MVN_CMD%
echo.

:: 3) Projeyi derle ve calistirilabilir JAR olustur
echo [BILGI] Proje derleniyor ve paketleniyor (mvn clean package)...
call "%MVN_CMD%" clean package
if errorlevel 1 (
    echo.
    echo [HATA] Derleme sirasinda hata olustu.
    goto :fail
)

if not exist "target\coffee-java.jar" (
    echo [HATA] target\coffee-java.jar olusturulamadi.
    goto :fail
)

echo.
echo ==================================================
echo   [BASARILI] Kurulum tamamlandi!
echo   Uygulamayi acmak icin: calistirma\baslat.bat
echo ==================================================
if /i not "%~1"=="--no-pause" pause
exit /b 0

:fail
echo.
if /i not "%~1"=="--no-pause" pause
exit /b 1

:: --------------------------------------------------
:: Yardimci: Sistemdeki JDK 21+ dizinini bulur
:: --------------------------------------------------
:find_jdk21
set "FOUND_JAVA_HOME="

:: 1) Mevcut JAVA_HOME 21+ mi kontrol et
if not defined JAVA_HOME goto :scan_path_javac
if not exist "%JAVA_HOME%\bin\javac.exe" goto :scan_path_javac
"%JAVA_HOME%\bin\javac.exe" -version 2>&1 | findstr /R " 2[1-9]" >nul
if not errorlevel 1 (
    set "FOUND_JAVA_HOME=%JAVA_HOME%"
    exit /b 0
)

:scan_path_javac
:: 2) PATH uzerindeki javac 21+ mi kontrol et
for /f "delims=" %%C in ('where javac.exe 2^>nul') do (
    "%%~fC" -version 2>&1 | findstr /R " 2[1-9]" >nul
    if not errorlevel 1 (
        for %%P in ("%%~dpC..") do set "FOUND_JAVA_HOME=%%~fP"
        exit /b 0
    )
)

:: 3) Standart Windows JDK dizinlerini tara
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
            if exist "%%~fD\bin\javac.exe" set "FOUND_JAVA_HOME=%%~fD"
        )
    )
)
exit /b 0

:: --------------------------------------------------
:: Yardimci: Sistemdeki mvn.cmd yolunu bulur
:: --------------------------------------------------
:find_mvn
set "MVN_CMD="
for /f "delims=" %%M in ('where mvn.cmd 2^>nul') do (
    set "MVN_CMD=%%M"
    exit /b 0
)
for %%R in ("%USERPROFILE%\tools" "C:\Program Files\Apache" "C:\Program Files\Maven" "C:") do (
    if exist "%%~R" (
        for /d %%D in ("%%~R\apache-maven-*" "%%~R\maven-*") do (
            if exist "%%~fD\bin\mvn.cmd" set "MVN_CMD=%%~fD\bin\mvn.cmd"
        )
    )
)
exit /b 0
