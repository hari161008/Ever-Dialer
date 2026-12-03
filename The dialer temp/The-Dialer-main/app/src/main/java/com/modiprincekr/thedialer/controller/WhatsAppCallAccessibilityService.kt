package com.modiprincekr.thedialer.controller

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import com.modiprincekr.thedialer.controller.util.PreferenceManager

class WhatsAppCallAccessibilityService : AccessibilityService() {

    private var isCallOverlayShown = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg != "com.whatsapp" && pkg != "com.whatsapp.w4b") return

        val prefs = PreferenceManager(this)
        if (!prefs.isWhatsAppCallBubbleEnabled()) return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val className = event.className?.toString() ?: ""
        val isNonCallScreen = className.contains("HomeActivity", ignoreCase = true) ||
            className.contains("Conversation", ignoreCase = true) ||
            className.contains("Contact", ignoreCase = true) ||
            className.contains("Settings", ignoreCase = true) ||
            className.contains("Status", ignoreCase = true) ||
            className.contains("CallsHistory", ignoreCase = true)

        if (isNonCallScreen) {
            if (isCallOverlayShown) {
                isCallOverlayShown = false
                hideBubbleIfCallEnded()
            }
            return
        }

        val isStrictVoipActivity = className.contains("VoipActivity", ignoreCase = true) ||
            className.contains("VoipInCall", ignoreCase = true) ||
            className.contains("InCallActivity", ignoreCase = true)

        val rootNode = rootInActiveWindow
        val callDetected = isStrictVoipActivity || isActiveCallScreen(rootNode)
        if (callDetected) {
            val callerName = extractCallerName(rootNode) ?: "WhatsApp Call"
            isCallOverlayShown = true
            showBubble(callerName)
        } else if (isCallOverlayShown) {
            isCallOverlayShown = false
            hideBubbleIfCallEnded()
        }
    }

    private fun showBubble(callerName: String) {
        try {
            val intent = Intent(WhatsAppCallBubbleService.ACTION_SHOW_WHATSAPP_BUBBLE).apply {
                setClass(this@WhatsAppCallAccessibilityService, WhatsAppCallBubbleService::class.java)
                putExtra(WhatsAppCallBubbleService.EXTRA_CALLER_NAME, callerName)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        } catch (_: Exception) {}
    }

    private fun hideBubbleIfCallEnded() {
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
            val mode = am?.mode ?: android.media.AudioManager.MODE_NORMAL
            if (mode == android.media.AudioManager.MODE_IN_COMMUNICATION || mode == android.media.AudioManager.MODE_IN_CALL) {
                return
            }
            val intent = Intent(WhatsAppCallBubbleService.ACTION_HIDE_WHATSAPP_BUBBLE).apply {
                setClass(this@WhatsAppCallAccessibilityService, WhatsAppCallBubbleService::class.java)
            }
            startService(intent)
        } catch (_: Exception) {}
    }

    private data class CallNodeScanResult(
        var hasEndCall: Boolean = false,
        var hasCallAudioToggle: Boolean = false,
        var hasSwitchCamera: Boolean = false,
        var hasCallStateLabel: Boolean = false,
        var hasVoipViewId: Boolean = false
    ) {
        fun isCallScreen(): Boolean =
            hasVoipViewId || (hasEndCall && (hasCallAudioToggle || hasSwitchCamera || hasCallStateLabel))
    }

    private fun isActiveCallScreen(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false
        val scan = CallNodeScanResult()
        scanNodeForCallControls(node, scan, depth = 0)
        return scan.isCallScreen()
    }

    private fun scanNodeForCallControls(
        node: AccessibilityNodeInfo?,
        scan: CallNodeScanResult,
        depth: Int
    ) {
        if (node == null || depth > 12 || scan.isCallScreen()) return

        val viewId = node.viewIdResourceName?.lowercase() ?: ""
        if (viewId.contains("voip_call") || viewId.contains("end_call_btn") || viewId.contains("call_controls")) {
            scan.hasVoipViewId = true
            return
        }

        val desc = node.contentDescription?.toString()?.trim()?.lowercase() ?: ""
        val txt = node.text?.toString()?.trim()?.lowercase() ?: ""
        val label = if (desc.isNotEmpty()) desc else txt

        if (label.isNotEmpty() && label.length <= 42) {
            if (label == "end call" || label == "leave call" || label == "hang up" || label == "decline") {
                scan.hasEndCall = true
            } else if (label == "mute" || label == "unmute" || label == "speaker" || label == "audio") {
                scan.hasCallAudioToggle = true
            } else if (label.contains("switch camera") || label.contains("flip camera")) {
                scan.hasSwitchCamera = true
            } else if (label == "ringing" || label == "calling" || label.contains("calling...") || label.contains("end-to-end encrypted")) {
                scan.hasCallStateLabel = true
            }
        }

        for (i in 0 until node.childCount) {
            scanNodeForCallControls(node.getChild(i), scan, depth + 1)
            if (scan.isCallScreen()) return
        }
    }

    private fun extractCallerName(node: AccessibilityNodeInfo?): String? {
        if (node == null) return null
        val viewId = node.viewIdResourceName?.lowercase() ?: ""
        if (viewId.contains("contact_name") || viewId.contains("call_name") || viewId.contains("caller")) {
            val t = node.text?.toString()?.trim()
            if (!t.isNullOrBlank()) return t
        }
        for (i in 0 until node.childCount) {
            val childRes = extractCallerName(node.getChild(i))
            if (childRes != null) return childRes
        }
        return null
    }

    override fun onInterrupt() {}

    companion object {
        fun isAccessibilityServiceEnabled(context: Context): Boolean {
            val expectedComponentName = ComponentName(context, WhatsAppCallAccessibilityService::class.java)
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
            if (!enabledServices.isNullOrBlank()) {
                val colonSplitter = TextUtils.SimpleStringSplitter(':')
                colonSplitter.setString(enabledServices)
                while (colonSplitter.hasNext()) {
                    val componentNameString = colonSplitter.next()
                    val enabledComponent = ComponentName.unflattenFromString(componentNameString)
                    if (enabledComponent != null && enabledComponent == expectedComponentName) {
                        return true
                    }
                }
            }
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            val list = am?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            if (list != null) {
                for (info in list) {
                    val sInfo = info.resolveInfo?.serviceInfo
                    if (sInfo != null && sInfo.packageName == context.packageName &&
                        sInfo.name == WhatsAppCallAccessibilityService::class.java.name
                    ) {
                        return true
                    }
                }
            }
            return false
        }

        fun openAccessibilitySettings(context: Context) {
            try {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }
}
