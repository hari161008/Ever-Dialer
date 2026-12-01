#!/system/bin/sh
MODDIR="${0%/*}"
. "$MODDIR/utils.sh"

# Wait for boot completion
until [ "$(getprop sys.boot_completed)" = "1" ]; do
    sleep 2
done

# Wait for PackageManager to settle
until pm path android >/dev/null 2>&1; do
    sleep 2
done
sleep 3

# Ensure Ever Dialer is enabled
pm enable "$PKG_NAME" >/dev/null 2>&1 || true

# Ensure replaced stock dialers stay disabled if still present
if [ -f "$MODDIR/replaced_dialers.txt" ]; then
    while IFS= read -r stock_pkg; do
        [ -z "$stock_pkg" ] && continue
        pm disable-user --user 0 "$stock_pkg" >/dev/null 2>&1 || true
    done < "$MODDIR/replaced_dialers.txt"
fi

# Grant all runtime & special permissions and set as default dialer
grant_all_permissions "$PKG_NAME"
set_default_dialer "$PKG_NAME"
