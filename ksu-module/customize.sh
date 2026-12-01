#!/system/bin/sh
SKIPUNZIP=0

MODULE_ARCH="__MODULE_ARCH__"

. "$MODPATH/utils.sh"

if [ -n "$MODULE_ARCH" ] && [ "$MODULE_ARCH" != "__MODULE_ARCH__" ] && [ "$MODULE_ARCH" != "$ARCH" ]; then
    abort "! Wrong architecture! Your device: $ARCH, Module: $MODULE_ARCH"
fi

APK_DIR="$MODPATH/system/priv-app/EverDialer"
APK_PATH="$APK_DIR/EverDialer.apk"

if [ ! -f "$APK_PATH" ]; then
    abort "! EverDialer.apk not found in module!"
fi

case "$ARCH" in
    arm)
        ARCH_LIB="armeabi-v7a"
        LIB_DIR="arm"
        ;;
    arm64)
        ARCH_LIB="arm64-v8a"
        LIB_DIR="arm64"
        ;;
    x86)
        ARCH_LIB="x86"
        LIB_DIR="x86"
        ;;
    x64)
        ARCH_LIB="x86_64"
        LIB_DIR="x86_64"
        ;;
    *)
        abort "! Unsupported architecture: $ARCH"
        ;;
esac

ui_print "- Architecture: $ARCH ($ARCH_LIB)"

# Extract native libraries for system/priv-app compatibility
NATIVE_LIB_PATH="$APK_DIR/lib/$LIB_DIR"
mkdir -p "$NATIVE_LIB_PATH"
if unzip -o -j "$APK_PATH" "lib/${ARCH_LIB}/*.so" -d "$NATIVE_LIB_PATH" >/dev/null 2>&1; then
    if [ -z "$(ls -A "$NATIVE_LIB_PATH" 2>/dev/null)" ]; then
        rmdir "$NATIVE_LIB_PATH" "$APK_DIR/lib" 2>/dev/null || true
    else
        ui_print "- Extracted native libraries for $ARCH_LIB"
    fi
else
    rmdir "$NATIVE_LIB_PATH" "$APK_DIR/lib" 2>/dev/null || true
fi

# Detect stock dialer packages
STOCK_CANDIDATES="
com.android.dialer
com.google.android.dialer
com.samsung.android.dialer
com.sec.android.app.dialer
com.miui.dialer
com.oplus.dialer
com.coloros.dialer
com.oneplus.dialer
com.asus.dialer
com.motorola.dialer
com.nothing.dialer
com.sonymobile.android.dialer
com.lge.dialer
"

ROLE_HOLDERS=$(cmd role get-role-holders android.app.role.DIALER 2>/dev/null | tr ',' ' ')
DEF_DIALER=$(telecom get-default-dialer 2>/dev/null || true)

ALL_CANDIDATES="$STOCK_CANDIDATES $ROLE_HOLDERS $DEF_DIALER"
REPLACED_FILE="$MODPATH/replaced_dialers.txt"
: > "$REPLACED_FILE"

ui_print "- Scanning for stock dialers to replace..."

for pkg in $ALL_CANDIDATES; do
    pkg=$(echo "$pkg" | tr -d '[:space:]')
    [ -z "$pkg" ] && continue
    case "$pkg" in
        "$PKG_NAME"|com.android.phone|com.android.server.telecom|android|null|none)
            continue
            ;;
    esac

    if grep -Fxq "$pkg" "$REPLACED_FILE" 2>/dev/null; then
        continue
    fi

    PKG_PATH_LINE=$(pmex path "$pkg" | head -n1)
    if [ -z "$PKG_PATH_LINE" ] || ! echo "$PKG_PATH_LINE" | grep -q "^package:"; then
        continue
    fi

    ui_print "  * Found stock dialer: $pkg"
    echo "$pkg" >> "$REPLACED_FILE"

    # Remove any Play Store / user updates to the system dialer
    pmex uninstall-system-updates "$pkg" >/dev/null 2>&1 || true

    # Re-query path after uninstalling updates
    PKG_PATH_LINE=$(pmex path "$pkg" | head -n1)
    APK_SYS_PATH=${PKG_PATH_LINE#package:}
    APP_SYS_DIR=${APK_SYS_PATH%/*}

    # Create systemless .replace marker for KernelSU / Magisk overlay
    case "$APP_SYS_DIR" in
        /system/*)
            REL_DIR="${APP_SYS_DIR#/}"
            mkdir -p "$MODPATH/$REL_DIR"
            touch "$MODPATH/$REL_DIR/.replace"
            ui_print "    -> Systemless replace: /$REL_DIR"
            ;;
        /product/*|/system_ext/*|/vendor/*)
            REL_DIR="system/${APP_SYS_DIR#/}"
            mkdir -p "$MODPATH/$REL_DIR"
            touch "$MODPATH/$REL_DIR/.replace"
            ui_print "    -> Systemless replace: /$REL_DIR"
            ;;
    esac

    # Also disable for user 0 so it doesn't interfere before or after reboot
    pmex disable-user --user 0 "$pkg" >/dev/null 2>&1 || true
done

# Install Ever Dialer immediately as well so it works before/after reboot
ui_print "- Installing Ever Dialer..."
if ! INSTALL_OUT=$(pmex install -r -g "$APK_PATH"); then
    ui_print "  ! pm install note: $INSTALL_OUT"
    ui_print "  * Ever Dialer will be loaded from /system/priv-app on reboot"
else
    ui_print "- Installed Ever Dialer successfully"
fi

ui_print "- Granting all permissions & setting default dialer..."
grant_all_permissions "$PKG_NAME"
set_default_dialer "$PKG_NAME"

# Set permissions for system files
set_perm_recursive "$MODPATH/system" 0 0 0755 0644
if [ -d "$APK_DIR/lib" ]; then
    set_perm_recursive "$APK_DIR/lib" 0 0 0755 0755
fi
set_perm "$MODPATH/service.sh" 0 0 0755
set_perm "$MODPATH/uninstall.sh" 0 0 0755
set_perm "$MODPATH/utils.sh" 0 0 0755

ui_print "- Done! Please reboot to finalize systemless dialer replacement."
