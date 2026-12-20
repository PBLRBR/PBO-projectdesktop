@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo Java belum tersedia. Install JDK 17 atau lebih baru.
  pause
  exit /b 1
)
call "Siapkan-Driver.bat"
if errorlevel 1 exit /b 1
java -cp "dist\SIMART-Desktop.jar;lib\postgresql-42.7.15.jar" id.ac.polinema.simart.Main
if errorlevel 1 pause
