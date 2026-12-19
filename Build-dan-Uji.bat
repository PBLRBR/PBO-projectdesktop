@echo off
cd /d "%~dp0"
if not exist target\classes mkdir target\classes
if not exist target\test-classes mkdir target\test-classes
if not exist dist mkdir dist
(for /r src\main\java %%f in (*.java) do @echo "%%f") > target\sources.txt
javac --release 17 -encoding UTF-8 -d target\classes @target\sources.txt
if errorlevel 1 goto fail
xcopy /E /I /Y "src\main\resources" "target\classes" >nul
if errorlevel 1 goto fail
jar --create --file dist\SIMART-Desktop.jar --main-class id.ac.polinema.simart.Main -C target\classes .
if errorlevel 1 goto fail
javac --release 17 -encoding UTF-8 -cp target\classes -d target\test-classes src\test\java\id\ac\polinema\simart\*.java
if errorlevel 1 goto fail
jar --create --file dist\SIMART-Desktop-Tests.jar -C target\test-classes .
if errorlevel 1 goto fail
java -cp "target\classes;target\test-classes" id.ac.polinema.simart.BusinessFlowTest
if errorlevel 1 goto fail
java -cp "target\classes;target\test-classes" id.ac.polinema.simart.GuiSmokeTest
if errorlevel 1 goto fail
echo Build dan pengujian berhasil.
pause
exit /b 0
:fail
echo Build atau pengujian gagal. Periksa pesan di atas.
pause
exit /b 1
