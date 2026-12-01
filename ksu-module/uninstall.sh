#!/system/bin/sh
MODDIR="${0%/*}"

if [ -f "$MODDIR/replaced_dialers.txt" ]; then
    while IFS= read -r stock_pkg; do
        [ -z "$stock_pkg" ] && continue
        pm enable "$stock_pkg" >/dev/null 2>&1 || true
    done < "$MODDIR/replaced_dialers.txt"
fi
