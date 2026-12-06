package com.smartedge.gestures

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class EdgeAccessibilityService : AccessibilityService() {
    companion object { const val ACTION_GLOBAL = "com.smartedge.gestures.GLOBAL" }
    override fun onServiceConnected() { super.onServiceConnected() }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_GLOBAL) {
            when(intent.getIntExtra("action",0)) {
                AccessibilityServiceGlobal.HOME -> performGlobalAction(GLOBAL_ACTION_HOME)
                AccessibilityServiceGlobal.BACK -> performGlobalAction(GLOBAL_ACTION_BACK)
                AccessibilityServiceGlobal.RECENTS -> performGlobalAction(GLOBAL_ACTION_RECENTS)
                AccessibilityServiceGlobal.SCREENSHOT -> if(android.os.Build.VERSION.SDK_INT>=28) performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }
}
