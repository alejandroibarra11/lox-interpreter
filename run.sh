#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC_DIR="${ROOT_DIR}/src/lox"
BUILD_DIR="${ROOT_DIR}/build/classes"

echo "Building Lox sources..."
rm -rf "${BUILD_DIR}"
mkdir -p "${BUILD_DIR}"

javac -d "${BUILD_DIR}" "${SRC_DIR}"/*.java

echo "Starting Lox interpreter..."
echo "----------------"
cat "$@"
echo "----------------"
java -cp "${BUILD_DIR}" lox.Lox "$@"
