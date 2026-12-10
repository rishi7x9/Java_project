@echo off
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out -cp "lib/*" @sources.txt
if errorlevel 1 (
    echo Compile failed.
    pause
    exit /b 1
)
del sources.txt
java -cp "out;lib/*" Main
pause
