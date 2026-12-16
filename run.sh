#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac --release 17 --add-modules jdk.httpserver -d out src/campus/*.java
java --add-modules jdk.httpserver -cp out campus.Main "$@"
