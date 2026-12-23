@echo off
REM Compile and run (Windows). Run from this folder. MySQL must be running.
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib\mysql-connector-j-26.10.0.jar" -d out @sources.txt
if errorlevel 1 (del sources.txt & echo Compile failed. & pause & exit /b 1)
del sources.txt
java -cp "out;lib\mysql-connector-j-26.10.0.jar" Main
