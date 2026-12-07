@echo off
setlocal
pushd "%~dp0"
if errorlevel 1 exit /b 1

if not exist out mkdir out
setlocal EnableDelayedExpansion
(for /r src %%F in (*.java) do (
    set "source=%%~fF"
    echo "!source:\=/!"
)) > "out\sources.txt"
endlocal

javac -encoding UTF-8 -d out "@out/sources.txt"
set "buildExit=%errorlevel%"
popd
if not "%buildExit%"=="0" (
    echo BUILD FAILED
    exit /b %buildExit%
)
echo BUILD OK
