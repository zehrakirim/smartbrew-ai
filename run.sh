#!/usr/bin/env bash
set -euo pipefail

mkdir -p out/main out/test
find src/main/java -name "*.java" > out/sources_main.txt
javac -d out/main @out/sources_main.txt
javac -cp out/main -d out/test src/test/java/edu/mdu/smartbrew/SmartBrewTestSuite.java

MODE="${1:-interactive}"
if [ "$MODE" = "test" ]; then
    java -cp out/main:out/test edu.mdu.smartbrew.SmartBrewTestSuite
elif [ "$MODE" = "demo" ]; then
    java -cp out/main edu.mdu.smartbrew.ui.ConsoleApp --demo
else
    java -cp out/main edu.mdu.smartbrew.ui.ConsoleApp
fi
