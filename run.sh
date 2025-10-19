#!/bin/bash

echo "Running LOX LANG 💻"
javac src/lox/Lox.java
javac src/lox/Scanner.java
javac src/lox/Token.java
javac src/lox/TokenType.java
java src/lox/Lox $1 $2 $3
