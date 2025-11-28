package com.mlguide.app.training

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Manages user-created training data for custom guides
 */
data class CustomGuide(
    val id: String,
    val appPackage: String?,
    val intentText: String,  // User's query/action description
    val steps: List<String>,  // Step-by-step instructions
    val createdAt: Long = System.currentTimeMillis()
)

data class TrainingExample(
    val text: String,
    val intentId: Int,
    val appPackage: String?
)

class UserTrainingData(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("user_training", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val KEY_CUSTOM_GUIDES = "custom_guides"
        private const val KEY_TRAINING_EXAMPLES = "training_examples"
        private const val KEY_NEXT_INTENT_ID = "next_intent_id"
        
        // Start custom intent IDs from 100 to avoid conflicts with built-in intents (0-19)
        private const val CUSTOM_INTENT_START = 100
    }
    
    /**
     * Save a custom guide created by user
     */
    fun saveCustomGuide(guide: CustomGuide) {
        val guides = getCustomGuides().toMutableList()
        guides.add(guide)
        saveCustomGuides(guides)
    }
    
    /**
     * Get all custom guides
     */
    fun getCustomGuides(): List<CustomGuide> {
        val json = prefs.getString(KEY_CUSTOM_GUIDES, "[]") ?: "[]"
        val type = object : TypeToken<List<CustomGuide>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    /**
     * Delete a custom guide
     */
    fun deleteCustomGuide(guideId: String) {
        val guides = getCustomGuides().filter { it.id != guideId }
        saveCustomGuides(guides)
    }
    
    /**
     * Get custom guide by ID
     */
    fun getCustomGuide(guideId: String): CustomGuide? {
        return getCustomGuides().find { it.id == guideId }
    }
    
    /**
     * Save training examples for model training
     */
    fun saveTrainingExample(example: TrainingExample) {
        val examples = getTrainingExamples().toMutableList()
        examples.add(example)
        saveTrainingExamples(examples)
    }
    
    /**
     * Get all training examples
     */
    fun getTrainingExamples(): List<TrainingExample> {
        val json = prefs.getString(KEY_TRAINING_EXAMPLES, "[]") ?: "[]"
        val type = object : TypeToken<List<TrainingExample>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    /**
     * Clear all training examples
     */
    fun clearTrainingExamples() {
        prefs.edit().putString(KEY_TRAINING_EXAMPLES, "[]").apply()
    }
    
    /**
     * Get next available intent ID for custom intents
     */
    fun getNextIntentId(): Int {
        val current = prefs.getInt(KEY_NEXT_INTENT_ID, CUSTOM_INTENT_START)
        prefs.edit().putInt(KEY_NEXT_INTENT_ID, current + 1).apply()
        return current
    }
    
    /**
     * Generate training examples from custom guides
     */
    fun generateTrainingExamplesFromGuides(): List<TrainingExample> {
        val guides = getCustomGuides()
        val examples = mutableListOf<TrainingExample>()
        
        guides.forEach { guide ->
            // Generate multiple variations of the intent text
            val variations = generateTextVariations(guide.intentText)
            val intentId = guide.id.hashCode() % 1000 + CUSTOM_INTENT_START // Generate consistent ID
            
            variations.forEach { variation ->
                examples.add(TrainingExample(variation, intentId, guide.appPackage))
            }
        }
        
        return examples
    }
    
    /**
     * Generate text variations for better training
     */
    private fun generateTextVariations(text: String): List<String> {
        val variations = mutableListOf(text)
        val lower = text.lowercase()
        
        // Add variations
        if (lower.contains("how to")) {
            variations.add(lower.replace("how to", "").trim())
            variations.add("how to ${lower.replace("how to", "").trim()}")
        }
        if (lower.contains("make")) {
            variations.add(lower.replace("make", "create"))
            variations.add(lower.replace("make", "do"))
        }
        if (lower.contains("post")) {
            variations.add(lower.replace("post", "share"))
            variations.add(lower.replace("post", "upload"))
        }
        
        return variations.distinct()
    }
    
    private fun saveCustomGuides(guides: List<CustomGuide>) {
        val json = gson.toJson(guides)
        prefs.edit().putString(KEY_CUSTOM_GUIDES, json).apply()
    }
    
    private fun saveTrainingExamples(examples: List<TrainingExample>) {
        val json = gson.toJson(examples)
        prefs.edit().putString(KEY_TRAINING_EXAMPLES, json).apply()
    }
}

