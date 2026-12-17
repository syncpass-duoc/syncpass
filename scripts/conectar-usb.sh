#!/usr/bin/env bash
set -euo pipefail

proyecto_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
adb_bin="${ADB_BIN:-}"

if [[ -z "$adb_bin" ]] && command -v adb >/dev/null 2>&1; then
    adb_bin="$(command -v adb)"
fi

if [[ -z "$adb_bin" && -f "$proyecto_dir/local.properties" ]]; then
    sdk_dir="$(sed -n 's/^sdk\.dir=//p' "$proyecto_dir/local.properties" | head -n 1 | tr -d '\r')"
    if [[ -n "$sdk_dir" && -x "$sdk_dir/platform-tools/adb" ]]; then
        adb_bin="$sdk_dir/platform-tools/adb"
    fi
fi

if [[ -z "$adb_bin" ]]; then
    echo "No se encontró adb. Instala Android SDK Platform-Tools y configura sdk.dir en local.properties."
    exit 1
fi

if ! "$adb_bin" get-state; then
    echo "Conecta el teléfono por USB, activa la depuración USB y acepta la autorización en el teléfono."
    echo "Si hay varios dispositivos conectados, selecciona uno mediante ANDROID_SERIAL."
    exit 1
fi

"$adb_bin" reverse tcp:8080 tcp:8080
"$adb_bin" reverse tcp:8081 tcp:8081
"$adb_bin" reverse --list

echo "Conexión USB configurada para Registro (8080) y Actividades (8081)."
echo "Mantén ambos microservicios iniciados. Repite este script si reconectas el teléfono."
