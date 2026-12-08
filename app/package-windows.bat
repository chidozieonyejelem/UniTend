@echo off
REM Builds a Windows app folder with "UniTend.exe" that includes Java (run this on a Windows PC with JDK 17+)
cd /d "%~dp0"
if exist build rmdir /s /q build
mkdir build\classes
dir /s /b src\*.java > build\sources.txt
javac --release 17 -d build\classes @build\sources.txt || exit /b 1
jar --create --file build\UniTend.jar --main-class gui.UniTendApp -C build\classes . || exit /b 1
if exist dist rmdir /s /q dist
mkdir dist\input
copy build\UniTend.jar dist\input\
jpackage --type app-image --name UniTend --input dist\input --main-jar UniTend.jar --main-class gui.UniTendApp --add-modules java.base,java.desktop,java.prefs,java.xml --app-version 1.0.0 --dest dist || exit /b 1
rmdir /s /q dist\input
echo Built "dist\UniTend\UniTend.exe"
