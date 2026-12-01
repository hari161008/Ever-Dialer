#!/usr/bin/env bash
set -euo pipefail
shopt -s nullglob

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODULE_SRC="$ROOT_DIR/ksu-module"
APK_DIR_DEFAULT="$ROOT_DIR/app/build/outputs/apk/github/release"
APK_PATH="${APK_PATH:-}"
ARCH_ARG="${ARCH_ARG:-}"
OUT_DIR="${OUT_DIR:-$ROOT_DIR/build/release}"
UPDATE_JSON_BASE="${UPDATE_JSON_BASE:-}"

# Parse versionName and versionCode from app/build.gradle by default
VERSION_NAME="${VERSION_NAME:-$(grep -m1 'versionName' "$ROOT_DIR/app/build.gradle" | sed -E 's/.*"(.*)".*/\1/')}"
VERSION_CODE="${VERSION_CODE:-$(grep -m1 'versionCode' "$ROOT_DIR/app/build.gradle" | sed -E 's/.*=[[:space:]]*([0-9]+).*/\1/')}"

while [[ $# -gt 0 ]]; do
    case "$1" in
        --apk)
            APK_PATH="$2"
            shift 2
            ;;
        --arch)
            ARCH_ARG="$2"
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
        --update-json-base)
            UPDATE_JSON_BASE="$2"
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

if ! command -v zip >/dev/null 2>&1 && ! command -v python3 >/dev/null 2>&1; then
    echo "ERROR: 'zip' or 'python3' is required to package the KernelSU module" >&2
    exit 1
fi

VERSION_TAG="v${VERSION_NAME#v}"
mkdir -p "$OUT_DIR"
OUT_DIR="$(cd "$OUT_DIR" && pwd)"

map_ksu_arch() {
    case "$1" in
        arm64-v8a) echo "arm64" ;;
        armeabi-v7a) echo "arm" ;;
        x86_64) echo "x64" ;;
        x86) echo "x86" ;;
        *) echo "" ;;
    esac
}

detect_abi_from_filename() {
    local fname
    fname="$(basename "$1")"
    for abi in arm64-v8a armeabi-v7a x86_64 x86 universal; do
        if [[ "$fname" == *"-${abi}-"* || "$fname" == *"-${abi}."* ]]; then
            echo "$abi"
            return 0
        fi
    done
    echo "universal"
}

package_one() {
    local apk="$1"
    local abi="$2"
    local ksu_arch
    ksu_arch="$(map_ksu_arch "$abi")"

    local staging_dir
    staging_dir="$(mktemp -d)"
    cp -r "$MODULE_SRC"/. "$staging_dir"/

    mkdir -p "$staging_dir/system/priv-app/EverDialer"
    cp "$apk" "$staging_dir/system/priv-app/EverDialer/EverDialer.apk"

    local update_json=""
    if [ -n "$UPDATE_JSON_BASE" ]; then
        update_json="${UPDATE_JSON_BASE%/}/ever-dialer-${abi}-update.json"
    fi

    sed -i \
        -e "s|^version=.*|version=${VERSION_TAG}|" \
        -e "s|^versionCode=.*|versionCode=${VERSION_CODE}|" \
        -e "s|__ARCH_LABEL__|${abi}|g" \
        "$staging_dir/module.prop"

    if [ -n "$update_json" ]; then
        sed -i "s|^updateJson=.*|updateJson=${update_json}|" "$staging_dir/module.prop"
    else
        sed -i "/^updateJson=/d" "$staging_dir/module.prop"
    fi

    sed -i "s|__MODULE_ARCH__|${ksu_arch}|g" "$staging_dir/customize.sh"

    local zip_out="$OUT_DIR/ever-dialer-ksu-${VERSION_TAG}-${abi}.zip"
    local apk_out="$OUT_DIR/ever-dialer-${VERSION_TAG}-${abi}.apk"

    rm -f "$zip_out" "$apk_out"
    (
        cd "$staging_dir"
        if command -v zip >/dev/null 2>&1; then
            zip -r -9 "$zip_out" . -x '*.git*' >/dev/null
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
' "$zip_out"
        fi
    )
    cp "$apk" "$apk_out"
    rm -rf "$staging_dir"

    echo "Built [$abi]: $apk_out"
    echo "Built [$abi]: $zip_out"
}

if [ -n "$APK_PATH" ]; then
    if [ ! -f "$APK_PATH" ]; then
        echo "ERROR: APK not found at '$APK_PATH'" >&2
        exit 1
    fi
    abi="${ARCH_ARG:-$(detect_abi_from_filename "$APK_PATH")}"
    package_one "$APK_PATH" "$abi"
else
    APKS=("$APK_DIR_DEFAULT"/*.apk)
    if [ ${#APKS[@]} -eq 0 ]; then
        echo "ERROR: No APKs found in '$APK_DIR_DEFAULT'" >&2
        exit 1
    fi
    for apk in "${APKS[@]}"; do
        abi="$(detect_abi_from_filename "$apk")"
        package_one "$apk" "$abi"
    done
fi
