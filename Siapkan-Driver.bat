@echo off
setlocal
cd /d "%~dp0"
if exist "lib\postgresql-42.7.15.jar" exit /b 0
if not exist lib mkdir lib
echo Mengunduh driver PostgreSQL resmi dari Maven Central. Internet diperlukan pertama kali.
powershell -NoProfile -Command "$ErrorActionPreference='Stop'; [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $url='https://repo.maven.apache.org/maven2/org/postgresql/postgresql/42.7.15/postgresql-42.7.15.jar'; $dest='lib/postgresql-42.7.15.jar'; try { Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile ($dest+'.tmp'); Move-Item -Force ($dest+'.tmp') $dest } catch { Remove-Item ($dest+'.tmp') -ErrorAction SilentlyContinue; Write-Error $_; exit 1 }"
if errorlevel 1 (
  echo Gagal mengambil driver. Coba lagi dengan internet aktif, atau buka Maven project di NetBeans.
  pause
  exit /b 1
)
exit /b 0
