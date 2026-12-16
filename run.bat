@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac --release 17 --add-modules jdk.httpserver -d out src\campus\*.java
if errorlevel 1 exit /b 1
java --add-modules jdk.httpserver -cp out campus.Main %*
