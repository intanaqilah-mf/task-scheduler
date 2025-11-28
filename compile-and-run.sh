#!/bin/bash

echo "========================================"
echo " Advanced Task Scheduler - Build Script"
echo "========================================"
echo

echo "[1/3] Creating output directory..."
mkdir -p out

echo "[2/3] Compiling Java files..."
javac -d out src/main/java/com/scheduler/core/*.java
javac -d out -cp out src/main/java/com/scheduler/exceptions/*.java
javac -d out -cp out src/main/java/com/scheduler/observers/*.java
javac -d out -cp out src/main/java/com/scheduler/annotations/*.java
javac -d out -cp out src/main/java/com/scheduler/di/*.java
javac -d out -cp out src/main/java/com/scheduler/util/*.java
javac -d out -cp out src/main/java/com/scheduler/demo/*.java

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed!"
    exit 1
fi

echo "[3/3] Compilation successful!"
echo
echo "========================================"
echo " Running demonstration..."
echo "========================================"
echo

java -cp out com.scheduler.demo.SchedulerDemo

echo
echo "========================================"
echo " Demo completed!"
echo "========================================"
