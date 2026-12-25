#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p dist
build() {
    local version="$1" loader="$2"
    (cd "versions/$version" && gradle build --console=plain -x test)
    cp "versions/$version/$loader/build/libs/etude-1.0.0.jar" "dist/etude-1.0.0+$version-$loader.jar"
}
build 1.21.1 neoforge
build 1.21.11 fabric
build 1.21.11 neoforge
build 26.3 fabric
build 26.4.1 fabric
ls -lh dist
