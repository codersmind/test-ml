package com.mlguide.app.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.mlguide.app.ml.IntentClassifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Accessibility Service to detect current app and screen content
 */
class AppDetectionService : AccessibilityService() {

    private var intentClassifier: IntentClassifier? = null
    private var currentPackage: String? = null
    private var lastScreenText: String = ""
    
    companion object {
        var instance: AppDetectionService? = null
        var onAppDetected: ((String?, String) -> Unit)? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        intentClassifier = IntentClassifier(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let {
            when (it.eventType) {
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                    val packageName = it.packageName?.toString()
                    if (packageName != currentPackage) {
                        currentPackage = packageName
                        detectScreenContent()
                    }
                }
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                    detectScreenContent()
                }
                AccessibilityEvent.TYPE_VIEW_CLICKED -> {
                    detectScreenContent()
                }
            }
        }
    }

    private fun detectScreenContent() {
        CoroutineScope(Dispatchers.Main).launch {
            val rootNode = rootInActiveWindow
            val screenText = extractTextFromNode(rootNode)
            
            if (screenText != lastScreenText) {
                lastScreenText = screenText
                onAppDetected?.invoke(currentPackage, screenText)
            }
        }
    }

    private fun extractTextFromNode(node: AccessibilityNodeInfo?): String {
        if (node == null) return ""
        
        val text = StringBuilder()
        
        // Get text from current node
        node.text?.let { text.append(it).append(" ") }
        node.contentDescription?.let { text.append(it).append(" ") }
        
        // Recursively get text from children
        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                text.append(extractTextFromNode(child))
                child.recycle()
            }
        }
        
        return text.toString().trim()
    }

    override fun onInterrupt() {
        // Service interrupted
    }

    override fun onDestroy() {
        super.onDestroy()
        intentClassifier?.close()
        instance = null
    }

    fun getCurrentPackage(): String? = currentPackage
    fun getIntentClassifier(): IntentClassifier? = intentClassifier
    
    fun getScreenText(): String = lastScreenText
}

