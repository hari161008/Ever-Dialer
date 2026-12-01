#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODULE_SRC="$ROOT_DIR/ksu-module"
APK_PATH="${APK_PATH:-$ROOT_DIR/app/build/outputs/apk/github/release/app-github-release.apk}"
OUT_DIR="${OUT_DIR:-$ROOT_DIR/build/release}"
UPDATE_JSON_URL="${UPDATE_JSON_URL:-}"

# Parse versionName and versionCode from app/build.gradle by default
VERSION_NAME="${VERSION_NAME:-$(grep -m1 'versionName' "$ROOT_DIR/app/build.gradle" | sed -E 's/.*"(.*)".*/\1/')}"
VERSION_CODE="${VERSION_CODE:-$(grep -m1 'versionCode' "$ROOT_DIR/app/build.gradle" | sed -E 's/.*=[[:space:]]*([0-9]+).*/\1/')}"

while [[ $# -gt 0 ]]; do
    case "$1" in
        --apk)
            APK_PATH="$2"
            shift 2
            ;;
        --version)
            VERSION_NAME="$2"
            shift 2
            ;;
        --version-code)
            VERSION_CODE="$2"
            shift 2
            ;;
        --update-json)
            UPDATE_JSON_URL="$2"
            shift 2
            ;;
        --out-dir)
            OUT_DIR="$2"
            shift 2
            ;;
        *)
            echo "Unknown option: $1" >&2
            exit 1
            ;;
    esac
done

if [ ! -f "$APK_PATH" ]; then
    echo "ERROR: APK not found at '$APK_PATH'" >&2
    exit 1
fi

if ! command -v zip >/dev/null 2>&1 && ! command -v python3 >/dev/null 2>&1; then
    echo "ERROR: 'zip' or 'python3' is required to package the KernelSU module" >&2
    exit 1
fi

VERSION_TAG="v${VERSION_NAME#v}"
STAGING_DIR="$(mktemp -d)"
trap 'rm -rf "$STAGING_DIR"' EXIT

mkdir -p "$OUT_DIR"
OUT_DIR="$(cd "$OUT_DIR" && pwd)"
cp -r "$MODULE_SRC"/. "$STAGING_DIR"/

# Place APK in system/priv-app/EverDialer/EverDialer.apk
mkdir -p "$STAGING_DIR/system/priv-app/EverDialer"
cp "$APK_PATH" "$STAGING_DIR/system/priv-app/EverDialer/EverDialer.apk"

# Populate module.prop
sed -i \
    -e "s|^version=.*|version=${VERSION_TAG}|" \
    -e "s|^versionCode=.*|versionCode=${VERSION_CODE}|" \
    "$STAGING_DIR/module.prop"

if [ -n "$UPDATE_JSON_URL" ]; then
    sed -i "s|^updateJson=.*|updateJson=${UPDATE_JSON_URL}|" "$STAGING_DIR/module.prop"
else
    sed -i "/^updateJson=/d" "$STAGING_DIR/module.prop"
fi

# Package KernelSU module zip
ZIP_OUT="$OUT_DIR/ever-dialer-ksu-${VERSION_TAG}.zip"
APK_OUT="$OUT_DIR/ever-dialer-${VERSION_TAG}.apk"

rm -f "$ZIP_OUT" "$APK_OUT"
(
    cd "$STAGING_DIR"
    if command -v zip >/dev/null 2>&1; then
        zip -r -9 "$ZIP_OUT" . -x '*.git*'
    else
        python3 -c '
import os, sys, zipfile
out_zip = sys.argv[1]
with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
    for root, dirs, files in os.walk("."):
        dirs[:] = [d for d in dirs if d != ".git"]
        for f in files:
            p = os.path.join(root, f)
            zf.write(p, os.path.relpath(p, "."))
' "$ZIP_OUT"
    fi
)
cp "$APK_PATH" "$APK_OUT"

echo "Built APK: $APK_OUT"
echo "Built KernelSU module: $ZIP_OUT"
