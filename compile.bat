@echo off
cd /d "%~dp0"
if not exist lib mkdir lib
if not exist lib\h2-2.2.224.jar (
    echo Downloading H2 database driver...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar' -OutFile 'lib\h2-2.2.224.jar'"
)
if not exist bin mkdir bin
for /r src %%f in (*.java) do @echo %%f>> sources.txt
powershell -NoProfile -Command "$r=(Get-Location).Path; (Get-Content sources.txt) | ForEach-Object { $_.Substring($r.Length+1) } | Set-Content sources.txt -Encoding ASCII"
javac -encoding UTF-8 -d bin -cp "lib\h2-2.2.224.jar" @sources.txt
del sources.txt
if %ERRORLEVEL% EQU 0 (
    echo Compile OK. Run: run.bat
) else (
    echo Compile failed. Check Java JDK is installed.
)
pause
