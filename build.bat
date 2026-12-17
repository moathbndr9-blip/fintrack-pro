@echo off
setlocal
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build\classes
javac -encoding UTF-8 -d build\classes src\main\java\com\fintrack\*.java
if errorlevel 1 exit /b 1
jar --create --file build\fintrack-pro.jar --main-class com.fintrack.FinTrackApp -C build\classes .
if errorlevel 1 exit /b 1
echo Built build\fintrack-pro.jar
endlocal
