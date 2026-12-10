#!/bin/sh
mkdir -p out
javac -d out -cp "lib/*" $(find src -name "*.java") || exit 1
java -cp "out:lib/*" Main
