#!/usr/bin/env bash
set -euo pipefail

# Proje ana dizinine gec (calistirma klasorunun bir ust dizini)
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$PROJECT_ROOT"

echo "=================================================="
echo "  Coffee Java Kahve Sistemi - Kurulum (Linux)"
echo "=================================================="
echo "Proje dizini: $PROJECT_ROOT"
echo

run_privileged() {
    if [[ "${EUID:-$(id -u)}" -eq 0 ]]; then
        "$@"
    elif command -v sudo >/dev/null 2>&1; then
        sudo "$@"
    else
        echo "[HATA] Paket kurulumu icin root yetkisi veya 'sudo' gerekli." >&2
        return 1
    fi
}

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

find_jdk21() {
    if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/javac" && -x "$JAVA_HOME/bin/java" ]]; then
        if (( $(get_java_major "$JAVA_HOME/bin/java") >= 21 )); then
            echo "$JAVA_HOME"
            return 0
        fi
    fi

    if command -v javac >/dev/null 2>&1 && command -v java >/dev/null 2>&1; then
        local path_java resolved
        path_java="$(command -v java)"
        if (( $(get_java_major "$path_java") >= 21 )); then
            resolved="$(readlink -f "$path_java" 2>/dev/null || echo "$path_java")"
            echo "$(cd "$(dirname "$resolved")/.." && pwd)"
            return 0
        fi
    fi

    local dir
    for dir in /usr/lib/jvm/* "$HOME"/.sdkman/candidates/java/* "$HOME"/.jdks/*; do
        [[ -d "$dir" && -x "$dir/bin/javac" && -x "$dir/bin/java" ]] || continue
        if (( $(get_java_major "$dir/bin/java") >= 21 )); then
            echo "$dir"
            return 0
        fi
    done

    return 1
}

find_mvn() {
    if command -v mvn >/dev/null 2>&1; then
        command -v mvn
        return 0
    fi
    local candidate
    for candidate in "$HOME"/.local/tools/apache-maven-*/bin/mvn /opt/apache-maven-*/bin/mvn /opt/maven/bin/mvn; do
        if [[ -x "$candidate" ]]; then
            echo "$candidate"
            return 0
        fi
    done
    return 1
}

install_jdk21_linux() {
    echo "[BILGI] JDK 21 bulunamadi. Paket yoneticisi ile kuruluyor..."
    if command -v apt-get >/dev/null 2>&1; then
        run_privileged apt-get update
        run_privileged apt-get install -y openjdk-21-jdk
    elif command -v dnf >/dev/null 2>&1; then
        run_privileged dnf install -y java-21-openjdk-devel
    elif command -v pacman >/dev/null 2>&1; then
        run_privileged pacman -Sy --noconfirm jdk21-openjdk
    elif command -v zypper >/dev/null 2>&1; then
        run_privileged zypper install -y java-21-openjdk-devel
    elif command -v apk >/dev/null 2>&1; then
        run_privileged apk add openjdk21-jdk
    else
        echo "[HATA] Desteklenen bir paket yoneticisi bulunamadi. Lutfen OpenJDK 21 (GUI destekli) kurun." >&2
        exit 1
    fi
}

install_maven_linux() {
    echo "[BILGI] Apache Maven bulunamadi. Kuruluyor..."
    if command -v apt-get >/dev/null 2>&1; then
        run_privileged apt-get update && run_privileged apt-get install -y maven && return 0
    elif command -v dnf >/dev/null 2>&1; then
        run_privileged dnf install -y maven && return 0
    elif command -v pacman >/dev/null 2>&1; then
        run_privileged pacman -Sy --noconfirm maven && return 0
    elif command -v zypper >/dev/null 2>&1; then
        run_privileged zypper install -y maven && return 0
    elif command -v apk >/dev/null 2>&1; then
        run_privileged apk add maven && return 0
    fi

    # Yedek yontem: Resmi Apache arsivinden kullanici dizinine indir
    local mvn_ver="3.9.9"
    local tools_dir="$HOME/.local/tools"
    local archive="/tmp/apache-maven-${mvn_ver}-bin.tar.gz"
    local url="https://archive.apache.org/dist/maven/maven-3/${mvn_ver}/binaries/apache-maven-${mvn_ver}-bin.tar.gz"

    mkdir -p "$tools_dir"
    if command -v curl >/dev/null 2>&1; then
        curl -fsSL "$url" -o "$archive"
    elif command -v wget >/dev/null 2>&1; then
        wget -qO "$archive" "$url"
    else
        echo "[HATA] Maven indirmek icin 'curl' veya 'wget' bulunamadi." >&2
        exit 1
    fi
    tar -xzf "$archive" -C "$tools_dir"
    rm -f "$archive"
}

# 1) JDK 21+ kontrolu
if ! FOUND_JAVA_HOME="$(find_jdk21)"; then
    install_jdk21_linux
    FOUND_JAVA_HOME="$(find_jdk21)" || {
        echo "[HATA] JDK 21 kuruldu ancak dogrulanamadi." >&2
        exit 1
    }
fi

export JAVA_HOME="$FOUND_JAVA_HOME"
export PATH="$JAVA_HOME/bin:$PATH"
echo "[OK] JDK 21+ bulundu: $JAVA_HOME"

# 2) Maven kontrolu
if ! MVN_BIN="$(find_mvn)"; then
    install_maven_linux
    MVN_BIN="$(find_mvn)" || {
        echo "[HATA] Apache Maven kuruldu ancak bulunamadi." >&2
        exit 1
    }
fi
echo "[OK] Maven bulundu: $MVN_BIN"
echo

# 3) Derleme ve paketleme
echo "[BILGI] Proje derleniyor ve paketleniyor (mvn clean package)..."
"$MVN_BIN" clean package

if [[ ! -f "$PROJECT_ROOT/target/coffee-java.jar" ]]; then
    echo "[HATA] target/coffee-java.jar olusturulamadi." >&2
    exit 1
fi

chmod +x "$SCRIPT_DIR/kurulum.sh" "$SCRIPT_DIR/baslat.sh" 2>/dev/null || true

echo
echo "=================================================="
echo "  [BASARILI] Kurulum tamamlandi!"
echo "  Uygulamayi acmak icin: ./calistirma/baslat.sh"
echo "=================================================="
