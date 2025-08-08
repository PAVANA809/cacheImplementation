#!/bin/bash

# Cache Implementations Demo Runner
echo "=== Cache Implementations Project ==="
echo "Running demo of different cache implementations..."
echo

# Compile the project first
echo "Compiling project..."
mvn compile -q

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo
    echo "Running cache demo..."
    echo "=================="
    java -cp target/classes com.cache.implementations.CacheDemo
else
    echo "Compilation failed!"
    exit 1
fi
