@echo off
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\main\java\com\fintrack\*.java src\test\java\com\fintrack\*.java
if errorlevel 1 exit /b 1
java -ea -cp out com.fintrack.FinTrackSelfTest
endlocal
