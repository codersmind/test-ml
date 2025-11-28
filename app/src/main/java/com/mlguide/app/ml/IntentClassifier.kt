package com.mlguide.app.ml

import android.content.Context

/**
 * Intent Classifier wrapper that uses MobileGemmaModel
 */
class IntentClassifier(context: Context) {
    
    private val gemmaModel = MobileGemmaModel(context)
    private val modelTrainer = ModelTrainer(context)
    
    init {
        gemmaModel.setModelTrainer(modelTrainer)
    }
    
    // App package names we can guide
    private val supportedApps = mapOf(
        "com.twitter.android" to "Twitter",
        "com.twitter.x" to "Twitter X",
        "com.instagram.android" to "Instagram",
        "com.facebook.katana" to "Facebook",
        "com.facebook.orca" to "Messenger",
        "com.whatsapp" to "WhatsApp",
        "com.whatsapp.w4b" to "WhatsApp Business",
        "com.linkedin.android" to "LinkedIn",
        "com.youtube.android" to "YouTube",
        "com.snapchat.android" to "Snapchat",
        "com.pinterest" to "Pinterest"
    )
    
    /**
     * Classify intent using ML model
     */
    fun classifyIntent(
        currentPackage: String?,
        screenText: String,
        userQuery: String? = null
    ): MobileGemmaModel.IntentLabel {
        return gemmaModel.predictIntent(screenText, currentPackage, userQuery)
    }
    
    /**
     * Get app name from package
     */
    fun getAppName(packageName: String?): String {
        return packageName?.let { supportedApps[it] } ?: "Unknown App"
    }
    
    /**
     * Check if app is supported
     */
    fun isAppSupported(packageName: String?): Boolean {
        return packageName != null && supportedApps.containsKey(packageName)
    }
    
    /**
     * Get guidance steps for intent (checks custom guides first)
     */
    fun getGuidanceSteps(
        intent: MobileGemmaModel.IntentLabel,
        screenText: String? = null,
        currentPackage: String? = null
    ): List<String> {
        if (screenText != null && currentPackage != null) {
            return gemmaModel.getGuidanceStepsWithCustom(intent, screenText, currentPackage)
        }
        return gemmaModel.getGuidanceSteps(intent)
    }
    
    fun close() {
        gemmaModel.close()
    }
}

