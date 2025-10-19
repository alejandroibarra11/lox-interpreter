#!/bin/bash

echo "Running LOX LANG 💻"
javac lox/Lox.java
java lox/Lox $1 $2 $3
