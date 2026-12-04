@echo off
setlocal
pushd "%~dp0"
if errorlevel 1 exit /b 1

if not exist out\chronorunner\Main.class call build.bat
if errorlevel 1 (
    popd
    exit /b 1
)
java -cp out chronorunner.Main
set "gameExit=%errorlevel%"
popd
exit /b %gameExit%
