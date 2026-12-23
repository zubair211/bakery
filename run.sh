#!/bin/sh
# Compile and run (Linux/macOS). Run from this folder. MySQL must be running.
mkdir -p out
javac -encoding UTF-8 -cp "lib/mysql-connector-j-26.10.0.jar" -d out $(find src -name "*.java") || exit 1
java -cp "out:lib/mysql-connector-j-26.10.0.jar" Main
