#!/bin/bash
echo "================================================"
echo "  PUZZLE ARENA - Build Script"
echo "================================================"
echo ""

# Check Java
if ! command -v javac &>/dev/null; then
    echo "[ERROR] Java not found! Install JDK 11+ and add to PATH."
    exit 1
fi

# Classpath
if [ -f "lib/mysql-connector-j-8.0.33.jar" ]; then
    CP="src:lib/mysql-connector-j-8.0.33.jar"
    RUN_CP="out:lib/mysql-connector-j-8.0.33.jar"
else
    echo "[WARNING] MySQL connector JAR not found in lib/"
    echo "Download from: https://dev.mysql.com/downloads/connector/j/"
    CP="src"
    RUN_CP="out"
fi

mkdir -p out

echo "[1/3] Compiling Java sources..."
find src -name "*.java" | xargs javac -cp "$CP" -d out
if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed."
    exit 1
fi

echo "[2/3] Compilation successful!"
echo "[3/3] Launching Puzzle Arena..."
java -cp "$RUN_CP" Code.Main
