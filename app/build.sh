#!/bin/bash
#Compiles the app and builds a runnable jar (works on Windows and Mac with Java 17 or newer)
cd "$(dirname "$0")"
rm -rf build
mkdir -p build/classes
javac --release 17 -d build/classes $(find src -name "*.java") || exit 1
jar --create --file build/UniTend.jar --main-class gui.UniTendApp -C build/classes . || exit 1
echo "Built build/UniTend.jar"
