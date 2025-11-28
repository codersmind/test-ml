package com.mlguide.app.api

import android.content.Context
import android.util.Log
import com.mlguide.app.training.TrainingExample
import com.mlguide.app.training.UserTrainingData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.net.HttpURLConnection
import java.net.URL

/**
 * API service for cloud-based model training (OPTIONAL - FREE)
 * 
 * NOTE: This is completely optional. The app works 100% offline.
 * Cloud sync is only for sharing training data with community (optional).
 * 
 * Free options:
 * - Use Firebase (free tier)
 * - Use your own server
 * - Use GitHub as storage (free)
 * - Skip cloud sync entirely (recommended - works offline)
 */
class TrainingAPI(private val context: Context) {
    
    companion object {
        private const val TAG = "TrainingAPI"
        
        // OPTIONAL: Set to null to disable cloud sync (recommended for offline use)
        // If you want to use cloud sync, you can use:
        // 1. Firebase (free tier): https://firebase.google.com
        // 2. Your own server
        // 3. GitHub API (free): https://api.github.com
        // 4. Or any free backend service
        
        // Set to null to disable cloud sync (works 100% offline)
        private const val API_BASE_URL: String? = null  // null = offline only
        
        // Only used if API_BASE_URL is not null
        private const val ENDPOINT_UPLOAD = "/training/upload"
        private const val ENDPOINT_DOWNLOAD = "/training/download"
    }
    
    /**
     * Upload user training data to cloud for model improvement
     * 
     * NOTE: This is OPTIONAL. App works 100% offline without this.
     * Returns false if cloud sync is disabled (offline mode).
     */
    suspend fun uploadTrainingData(): Boolean = withContext(Dispatchers.IO) {
        // Check if cloud sync is enabled
        if (API_BASE_URL == null) {
            Log.d(TAG, "Cloud sync disabled - using offline mode only")
            return@withContext false
        }
        
        try {
            val userTrainingData = UserTrainingData(context)
            val examples = userTrainingData.getTrainingExamples()
            
            if (examples.isEmpty()) {
                Log.d(TAG, "No training data to upload")
                return@withContext false
            }
            
            val json = buildTrainingDataJson(examples)
            val url = URL("$API_BASE_URL$ENDPOINT_UPLOAD")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            connection.outputStream.use { output ->
                output.write(json.toByteArray())
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Upload response: $responseCode")
            
            responseCode == 200 || responseCode == 201
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading training data", e)
            // Fail silently - offline mode continues to work
            false
        }
    }
    
    /**
     * Download improved model from cloud
     * 
     * NOTE: This is OPTIONAL. App works 100% offline without this.
     * Returns false if cloud sync is disabled (offline mode).
     */
    suspend fun downloadImprovedModel(): Boolean = withContext(Dispatchers.IO) {
        // Check if cloud sync is enabled
        if (API_BASE_URL == null) {
            Log.d(TAG, "Cloud sync disabled - using offline mode only")
            return@withContext false
        }
        
        try {
            val url = URL("$API_BASE_URL$ENDPOINT_DOWNLOAD")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            if (responseCode == 200) {
                val modelBytes = connection.inputStream.readBytes()
                
                // Save model to internal storage
                context.openFileOutput("improved_model.tflite", Context.MODE_PRIVATE).use { output ->
                    output.write(modelBytes)
                }
                
                Log.d(TAG, "Model downloaded: ${modelBytes.size} bytes")
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading model", e)
            // Fail silently - offline mode continues to work
            false
        }
    }
    
    /**
     * Check if cloud sync is enabled
     */
    fun isCloudSyncEnabled(): Boolean {
        return API_BASE_URL != null
    }
    
    /**
     * Build JSON from training examples
     */
    private fun buildTrainingDataJson(examples: List<TrainingExample>): String {
        val json = StringBuilder("{\"examples\":[")
        examples.forEachIndexed { index, example ->
            if (index > 0) json.append(",")
            json.append("""
                {"text":"${example.text}","intent_id":${example.intentId},"app_package":"${example.appPackage ?: ""}"}
            """.trimIndent())
        }
        json.append("]}")
        return json.toString()
    }
}

