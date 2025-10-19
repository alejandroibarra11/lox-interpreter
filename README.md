# Lox Scanner Tests

This project includes comprehensive tests for the Lox Scanner implementation.

## Running Tests

### Option 1: Using Maven (Recommended)
```bash
mvn test
```

### Option 2: Using the test script
```bash
./test.sh
```

### Option 3: Manual compilation and execution
```bash
# Compile main classes
javac -d target/classes src/lox/*.java

# Compile test classes (requires JUnit 5 in classpath)
javac -cp "target/classes:lib/*" -d target/test-classes src/test/java/lox/*.java

# Run tests
java -cp "target/classes:target/test-classes:lib/*" org.junit.platform.console.ConsoleLauncher --scan-classpath
```

## Test Coverage

The test suite covers:

- **Single character tokens**: `(){}.,+-;*`
- **Two character tokens**: `!=`, `==`, `<=`, `>=`, `<`, `>`, `=`, `!`
- **Keywords**: All Lox keywords (`and`, `class`, `else`, `false`, `for`, `fun`, `if`, `nil`, `or`, `print`, `return`, `super`, `this`, `true`, `var`, `while`)
- **Identifiers**: Variable names with underscores and numbers
- **Numbers**: Integers and decimal numbers
- **Strings**: String literals with proper escaping
- **Comments**: Single-line comments (`//`)
- **Whitespace**: Spaces, tabs, carriage returns, and newlines
- **Error cases**: Unterminated strings and unexpected characters
- **Complex expressions**: Mixed token sequences

## Test Structure

- `ScannerTest.java`: Main test class with comprehensive test cases
- Each test method focuses on a specific aspect of tokenization
- Tests verify both token types and literal values
- Error handling is tested by checking the `Lox.hadError` flag

## Dependencies

- Java 11 or higher
- JUnit 5 (Jupiter)
- Maven (optional, for easier dependency management)
