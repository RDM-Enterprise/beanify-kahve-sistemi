#!/usr/bin/env bash
set -euo pipefail

# Proje ana dizinine gec (data/users.json ve target/coffee-java.jar icin)
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$PROJECT_ROOT"

get_java_major() {
    local java_bin="$1"
    [[ -x "$java_bin" ]] || { echo 0; return; }
    local ver_line ver
    ver_line="$("$java_bin" -version 2>&1 | head -n 1)"
    ver="$(echo "$ver_line" | sed -nE 's/.*version "([0-9]+(\.[0-9]+)?).*/\1/p')"
    if [[ -z "$ver" ]]; then
        echo 0
    elif [[ "$ver" == 1.* ]]; then
        echo "${ver#1.}" | cut -d. -f1
    else
        echo "$ver" | cut -d. -f1
    fi
}

find_java21_bin() {
    if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" ]]; then
        if (( $(get_java_major "$JAVA_HOME/bin/java") >= 21 )); then
            echo "$JAVA_HOME/bin/java"
            return 0
        fi
    fi

    if command -v java >/dev/null 2>&1; then
        local path_java
        path_java="$(command -v java)"
        if (( $(get_java_major "$path_java") >= 21 )); then
            echo "$path_java"
            return 0
        fi
    fi

    local dir
    for dir in /usr/lib/jvm/* "$HOME"/.sdkman/candidates/java/* "$HOME"/.jdks/*; do
        [[ -d "$dir" && -x "$dir/bin/java" ]] || continue
        if (( $(get_java_major "$dir/bin/java") >= 21 )); then
            echo "$dir/bin/java"
            return 0
        fi
    done

    return 1
}

# JAR yoksa once kurulumu calistir
if [[ ! -f "$PROJECT_ROOT/target/coffee-java.jar" ]]; then
    echo "[BILGI] target/coffee-java.jar bulunamadi. Ilk kurulum baslatiliyor..."
    bash "$SCRIPT_DIR/kurulum.sh"
fi

if ! JAVA_BIN="$(find_java21_bin)"; then
    echo "[HATA] Java 21+ bulunamadi. Lutfen once './calistirma/kurulum.sh' calistirin." >&2
    exit 1
fi

if [[ "$(uname -s)" == "Linux" && -z "${DISPLAY:-}" && -z "${WAYLAND_DISPLAY:-}" ]]; then
    echo "[HATA] Grafik arayuz (DISPLAY / WAYLAND_DISPLAY) bulunamadi. Coffee Java bir masaustu (Swing) uygulamasidir." >&2
    exit 1
fi

exec "$JAVA_BIN" -jar "$PROJECT_ROOT/target/coffee-java.jar" "$@"
