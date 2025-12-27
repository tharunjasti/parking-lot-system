#!/bin/bash

# Parking Lot System - Build and Run Script

echo "🚗 Parking Lot System"
echo "===================="
echo ""

# Clean
echo "Cleaning old build..."
rm -rf bin
mkdir -p bin

# Compile
echo "Compiling..."
javac -d bin \
    src/main/java/com/parkinglot/core/*.java \
    src/main/java/com/parkinglot/vehicle/*.java \
    src/main/java/com/parkinglot/spot/*.java \
    src/main/java/com/parkinglot/payment/*.java \
    src/main/java/com/parkinglot/strategy/*.java \
    src/main/java/com/parkinglot/display/*.java \
    src/main/java/com/parkinglot/*.java

if [ $? -eq 0 ]; then
    echo "✓ Compilation successful"
    echo ""
    
    # Run demo
    echo "Running demo..."
    echo "===================="
    echo ""
    java -cp bin com.parkinglot.ParkingLotDemo
    
    echo ""
    echo "===================="
    echo ""
    
    # Run tests
    echo "Compiling tests..."
    javac -cp bin -d bin src/test/java/com/parkinglot/*.java
    
    echo "Running tests..."
    echo "===================="
    echo ""
    java -cp bin com.parkinglot.ParkingLotTest
    
else
    echo "✗ Compilation failed"
    exit 1
fi
