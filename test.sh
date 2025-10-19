#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="${ROOT_DIR}/src/lox"
TEST_SRC_DIR="${ROOT_DIR}/src/test/lox"
BUILD_DIR="${ROOT_DIR}/build"
MAIN_CLASSES="${BUILD_DIR}/classes"
TEST_CLASSES="${BUILD_DIR}/test-classes"

echo "Compiling sources..."
rm -rf "${BUILD_DIR}"
mkdir -p "${MAIN_CLASSES}" "${TEST_CLASSES}"

javac -d "${MAIN_CLASSES}" "${SRC_DIR}"/*.java
javac -cp "${MAIN_CLASSES}" -d "${TEST_CLASSES}" "${TEST_SRC_DIR}/ScannerTest.java"

echo "Running Scanner tests..."
java -cp "${MAIN_CLASSES}:${TEST_CLASSES}" test.lox.ScannerTest
