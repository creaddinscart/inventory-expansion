#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

NAME="inventory-expansion"
VERSION="1.0.0"
RELEASE="25"

major_of() {
    "${1}/bin/javac" -version 2>&1 | sed -n 's/javac \([0-9][0-9]*\).*/\1/p' | head -1
}

usable() {
    [ -n "${1:-}" ] && [ -x "${1}/bin/javac" ] || return 1
    [ "$(major_of "${1}")" -ge 25 ] 2>/dev/null
}

find_jdk() {
    for candidate in "${JDK25_HOME:-}" "${JAVA_HOME:-}" \
        "$HOME"/.workbuddy/binaries/jdk/jdk-25*/Contents/Home "$HOME"/.workbuddy/binaries/jdk/jdk-25*; do
        if usable "${candidate}"; then
            echo "${candidate}"
            return 0
        fi
    done
    if [ -x "/usr/libexec/java_home" ]; then
        for version in 25 26; do
            if discovered="$(/usr/libexec/java_home -v "${version}" 2>/dev/null)" && usable "${discovered}"; then
                echo "${discovered}"
                return 0
            fi
        done
    fi
    if command -v javac >/dev/null 2>&1; then
        discovered="$(dirname "$(dirname "$(readlink -f "$(command -v javac)" 2>/dev/null || command -v javac)")")"
        if usable "${discovered}"; then
            echo "${discovered}"
            return 0
        fi
    fi
    echo "error: no JDK 25 found. Set JAVA_HOME or JDK25_HOME." >&2
    return 1
}

JDK="$(find_jdk)"
echo "jdk     ${JDK}"
echo "javac   $("${JDK}/bin/javac" -version 2>&1)"

CP="$(python3 "${ROOT}/tools/classpath.py")"
if [ -z "${CP}" ]; then
    echo "error: empty classpath" >&2
    exit 1
fi

rm -rf build/classes build/libs
mkdir -p build/classes build/libs

printf -- "-cp %s\n" "${CP}" > build/args.txt
find src/main/java -name '*.java' -print | sort > build/sources.txt

"${JDK}/bin/javac" \
    --release "${RELEASE}" \
    -encoding UTF-8 \
    -Xlint:all,-processing,-classfile \
    -d build/classes \
    "@build/args.txt" \
    "@build/sources.txt"

cp -R src/main/resources/. build/classes/

JAR="build/libs/${NAME}-${VERSION}.jar"
"${JDK}/bin/jar" --create --file "${JAR}" -C build/classes .
echo "output  ${ROOT}/${JAR}"
