#!/bin/bash

# Run tests for the Lox Scanner
echo "Running Scanner tests..."

# Check if Maven is available
if command -v mvn &> /dev/null; then
    echo "Using Maven to run tests..."
    mvn test
elif command -v javac &> /dev/null && command -v java &> /dev/null; then
    echo "Maven not found, running tests manually..."
    
    # Create test directory if it doesn't exist
    mkdir -p target/test-classes
    
    # Compile main classes
    echo "Compiling main classes..."
    javac -d target/classes src/lox/*.java
    
    # Compile test classes (assuming JUnit is in classpath)
    echo "Compiling test classes..."
    javac -cp "target/classes:lib/*" -d target/test-classes src/test/java/lox/*.java
    
    # Run tests
    echo "Running tests..."
    java -cp "target/classes:target/test-classes:lib/*" org.junit.platform.console.ConsoleLauncher --scan-classpath
else
    echo "Error: Java compiler not found. Please install Java JDK."
    exit 1
fi
