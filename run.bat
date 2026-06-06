@echo off
cd /d "%~dp0"
if not exist bin\Main.class (
    call compile.bat
)
java -cp "bin;lib\h2-2.2.224.jar" Main
pause
