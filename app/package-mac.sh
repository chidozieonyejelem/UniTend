#!/bin/bash
#Builds a Mac app (UniTend.app) that includes Java, so it opens with a double click
cd "$(dirname "$0")"
./build.sh || exit 1
rm -rf dist
mkdir -p dist/input
cp build/UniTend.jar dist/input/
jpackage --type app-image --name UniTend --input dist/input \
  --main-jar UniTend.jar --main-class gui.UniTendApp \
  --add-modules java.base,java.desktop,java.prefs,java.xml --app-version 1.0.0 --dest dist || exit 1
rm -rf dist/input
echo "Built dist/UniTend.app"
