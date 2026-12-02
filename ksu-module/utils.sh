#!/system/bin/sh

PKG_NAME="com.coolappstore.everdialer.by.svhp"

pmex() {
    OP=$(pm "$@" 2>&1 </dev/null)
    RET=$?
    echo "$OP"
    return $RET
}

grant_all_permissions() {
    pkg="${1:-$PKG_NAME}"

    # Grant all runtime permissions declared in the APK manifest
    PERMS=$(dumpsys package "$pkg" 2>/dev/null | awk '
        /requested permissions:/ { in_req=1; next }
        in_req && /^[[:space:]]*android\.permission\./ {
            gsub(/^[[:space:]]+/, "");
            sub(/:.*/, "");
            print;
            next
        }
        in_req && /^[[:space:]]*[a-zA-Z0-9_.]+:/ { in_req=0 }
    ')

    for perm in $PERMS; do
        pm grant --user 0 "$pkg" "$perm" >/dev/null 2>&1 || true
    done

    # Explicit fallback list of runtime permissions
    for perm in \
        android.permission.READ_PHONE_STATE \
        android.permission.RECORD_AUDIO \
        android.permission.BLUETOOTH_CONNECT \
        android.permission.BLUETOOTH_SCAN \
        android.permission.GET_ACCOUNTS \
        android.permission.READ_CONTACTS \
        android.permission.WRITE_CONTACTS \
        android.permission.READ_CALL_LOG \
        android.permission.WRITE_CALL_LOG \
        android.permission.READ_SMS \
        android.permission.RECEIVE_SMS \
        android.permission.SEND_SMS \
        android.permission.RECEIVE_MMS \
        android.permission.RECEIVE_WAP_PUSH \
        android.permission.CALL_PHONE \
        android.permission.ANSWER_PHONE_CALLS \
        android.permission.POST_NOTIFICATIONS \
        android.permission.WRITE_EXTERNAL_STORAGE \
        android.permission.READ_EXTERNAL_STORAGE; do
        pm grant --user 0 "$pkg" "$perm" >/dev/null 2>&1 || true
    done

    # Grant special / AppOps permissions
    for op in \
        SYSTEM_ALERT_WINDOW \
        MANAGE_EXTERNAL_STORAGE \
        REQUEST_INSTALL_PACKAGES \
        SCHEDULE_EXACT_ALARM \
        USE_EXACT_ALARM \
        ACCESS_NOTIFICATION_POLICY \
        GET_USAGE_STATS \
        USE_FULL_SCREEN_INTENT \
        WRITE_SETTINGS \
        MANAGE_ONGOING_CALLS \
        RUN_IN_BACKGROUND \
        RUN_ANY_IN_BACKGROUND; do
        appops set --user 0 "$pkg" "$op" allow >/dev/null 2>&1 || true
    done

    # Exempt from battery optimization & allow DND policy access
    dumpsys deviceidle whitelist +"$pkg" >/dev/null 2>&1 || true
    cmd notification allow_dnd "$pkg" >/dev/null 2>&1 || true
}

set_default_dialer() {
    pkg="${1:-$PKG_NAME}"
    cmd role add-role-holder --user 0 android.app.role.DIALER "$pkg" >/dev/null 2>&1 || true
    cmd role add-role-holder android.app.role.DIALER "$pkg" >/dev/null 2>&1 || true
    telecom set-default-dialer "$pkg" >/dev/null 2>&1 || true
}
