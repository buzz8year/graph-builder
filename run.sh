#!/bin/bash
# Launch the Graph Algorithms Visualizer (no IntelliJ needed).
# Usage:  ./run.sh          -> normal app
#         ./run.sh --demo   -> app + auto-run the slowed random demo
cd "$(dirname "$0")"
JAR=libs/flatlaf-3.4.jar
[ -f "$JAR" ] || { echo "Missing $JAR (download FlatLaf into libs/)"; exit 1; }
rm -rf /tmp/gav-run && mkdir -p /tmp/gav-run
find src -name '*.java' > /tmp/gav-sources.txt
javac -cp "$JAR" -d /tmp/gav-run @/tmp/gav-sources.txt || { echo "Compile failed"; exit 1; }
EXTRA=""
[ "$1" = "--demo" ] && EXTRA="-Ddemo.autostart=true"
exec java $EXTRA -Dapple.awt.application.appearance=dark -cp "/tmp/gav-run:$JAR" visualizer.ApplicationRunner
