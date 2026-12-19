@echo off
setlocal
cd /d "%~dp0"
call "Siapkan-Driver.bat"
if errorlevel 1 exit /b 1
java -cp "dist\SIMART-Desktop.jar;dist\SIMART-Desktop-Tests.jar;lib\postgresql-42.7.15.jar" id.ac.polinema.simart.PostgreSqlIntegrationTest
if errorlevel 1 echo Pengujian gagal. Periksa pesan di atas.
pause
