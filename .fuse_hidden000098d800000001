#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p dist
version=$(grep '^mod_version=' versions/1.21.11/gradle.properties | cut -d= -f2)
build() {
    local mc="$1" loader="$2"
    (cd "versions/$mc" && gradle build --console=plain -x test)
    cp "versions/$mc/$loader/build/libs/etude-$version.jar" "dist/etude-$version+$mc-$loader.jar"
}
build 1.21.1 neoforge
build 1.21.11 fabric
build 1.21.11 neoforge
build 26.3 fabric
build 26.3 neoforge
build 26.4.1 fabric
build 26.4.1 neoforge
ls -lh dist
