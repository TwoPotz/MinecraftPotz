#!/usr/bin/env bash
# Uso: ./build.sh <jar original refurbished_furniture-fabric-26.2-1.0.25.jar>
# Requiere git, python3 y JDK 25 (JAVA_HOME). Deja los jar en port/dist/.
set -euo pipefail
PORT=$(cd "$(dirname "$0")" && pwd)
[ $# -eq 1 ] && [ -f "$1" ] || { echo "Uso: $0 <jar original 26.2>" >&2; exit 1; }
JAR=$(cd "$(dirname "$1")" && pwd)/$(basename "$1")
. "$PORT/patches/bases.env"
WORK="$PORT/work"
[ ! -e "$WORK" ] || { echo "Borra $WORK antes de volver a compilar." >&2; exit 1; }

fetch() { # url destino commit parche
    git clone -q "$1" "$2"
    git -C "$2" checkout -q "$3"
    git -C "$2" apply --ignore-whitespace --whitespace=nowarn "$4"
}
fetch "${FRAMEWORK_REPO:-https://github.com/MrCrayfish/Framework}" "$WORK/framework" \
    "$FRAMEWORK_BASE" "$PORT/patches/framework-fabric-26.3.patch"
fetch "${FURNITURE_REPO:-https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished}" "$WORK/furniture" \
    "$FURNITURE_BASE" "$PORT/patches/furniture-26.3.patch"

python3 -I "$PORT/extract_resources.py" "$JAR" "$WORK/furniture"
python3 -I "$PORT/convert_data.py" "$WORK/furniture"
[ -z "${SKIP_BUILD:-}" ] || { echo "SKIP_BUILD: fuentes preparadas en $WORK"; exit 0; }

(cd "$WORK/framework" && sh gradlew :fabric:jar)
mkdir -p "$WORK/furniture/libs" "$PORT/dist"
cp "$WORK"/framework/fabric/build/libs/framework-fabric-*+26.3.jar "$WORK/furniture/libs/"
(cd "$WORK/furniture" && sh gradlew :fabric:jar)
cp "$WORK"/framework/fabric/build/libs/framework-fabric-*+26.3.jar \
   "$WORK"/furniture/fabric/build/libs/refurbished_furniture-fabric-*+26.3.jar "$PORT/dist/"
ls "$PORT/dist"
