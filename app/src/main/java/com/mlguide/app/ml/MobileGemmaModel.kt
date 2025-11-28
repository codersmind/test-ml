package com.mlguide.app.ml

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * Mobile-optimized Gemma 2B or similar small transformer model wrapper
 * Uses TensorFlow Lite for offline inference
 */
class MobileGemmaModel(context: Context) {
    
    private var interpreter: Interpreter? = null
    private val context = context.applicationContext
    
    // Tokenizer vocabulary (simplified - in production use proper tokenizer)
    private val vocabulary = mutableMapOf<String, Int>()
    private val reverseVocabulary = mutableMapOf<Int, String>()
    
    // Intent labels
    enum class IntentLabel(val id: Int, val label: String) : java.io.Serializable {
        OPEN_TWITTER(0, "open_twitter"),
        POST_TWITTER(1, "post_twitter"),
        LIKE_TWITTER(2, "like_twitter"),
        CHAT_TWITTER(3, "chat_twitter"),
        OPEN_FACEBOOK(4, "open_facebook"),
        POST_FACEBOOK(5, "post_facebook"),
        LIKE_FACEBOOK(6, "like_facebook"),
        CHAT_FACEBOOK(7, "chat_facebook"),
        OPEN_WHATSAPP(8, "open_whatsapp"),
        SEND_WHATSAPP(9, "send_whatsapp"),
        GROUP_WHATSAPP(10, "group_whatsapp"),
        STATUS_WHATSAPP(11, "status_whatsapp"),
        OPEN_INSTAGRAM(12, "open_instagram"),
        POST_INSTAGRAM(13, "post_instagram"),
        STORY_INSTAGRAM(14, "story_instagram"),
        LIKE_INSTAGRAM(15, "like_instagram"),
        CHAT_INSTAGRAM(16, "chat_instagram"),
        SEARCH(17, "search"),
        FOLLOW(18, "follow"),
        UNKNOWN(19, "unknown")
    }
    
    companion object {
        private const val MAX_SEQUENCE_LENGTH = 128
        private const val VOCAB_SIZE = 10000
        private const val MODEL_FILENAME = "gemma_2b_mobile.tflite"
        private const val VOCAB_FILENAME = "vocab.txt"
    }
    
    init {
        initializeVocabulary()
        loadModel()
    }
    
    /**
     * Initialize vocabulary from training data
     */
    private fun initializeVocabulary() {
        // Common words for social media guidance
        val commonWords = listOf(
            "open", "twitter", "facebook", "whatsapp", "instagram", "post", "tweet", "like", "chat", "message",
            "dm", "publish", "share", "comment", "follow", "search", "find", "send",
            "compose", "write", "button", "tap", "click", "icon", "heart", "reply",
            "retweet", "profile", "feed", "home", "explore", "notifications", "group",
            "status", "story", "reels", "photo", "video", "camera", "gallery", "attach",
            "contact", "new", "create", "add", "remove", "delete", "edit", "view"
        )
        
        commonWords.forEachIndexed { index, word ->
            vocabulary[word.lowercase()] = index + 1
            reverseVocabulary[index + 1] = word.lowercase()
        }
        
        // Add special tokens
        vocabulary["<PAD>"] = 0
        vocabulary["<UNK>"] = VOCAB_SIZE - 1
        reverseVocabulary[0] = "<PAD>"
        reverseVocabulary[VOCAB_SIZE - 1] = "<UNK>"
    }
    
    /**
     * Load TensorFlow Lite model
     */
    private fun loadModel() {
        try {
            // Try to load model from assets
            val modelFile = loadModelFile(MODEL_FILENAME)
            if (modelFile != null) {
                interpreter = Interpreter(modelFile)
            } else {
                // If model doesn't exist, use rule-based fallback
                // In production, you'd download or include the model
                android.util.Log.w("MobileGemmaModel", "Model file not found, using fallback")
            }
        } catch (e: Exception) {
            android.util.Log.e("MobileGemmaModel", "Error loading model", e)
        }
    }
    
    /**
     * Load model file from assets
     */
    private fun loadModelFile(filename: String): MappedByteBuffer? {
        return try {
            val assetManager = context.assets
            val fileDescriptor = assetManager.openFd(filename)
            val inputStream = FileInputStream(fileDescriptor.createInputStream())
            val fileChannel = inputStream.channel
            val startOffset = fileDescriptor.startOffset
            val declaredLength = fileDescriptor.declaredLength
            fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Tokenize input text
     */
    private fun tokenize(text: String): IntArray {
        val tokens = mutableListOf<Int>()
        val words = text.lowercase()
            .split(Regex("[\\s.,!?;:]+"))
            .filter { it.isNotEmpty() }
            .take(MAX_SEQUENCE_LENGTH)
        
        words.forEach { word ->
            tokens.add(vocabulary[word] ?: vocabulary["<UNK>"] ?: 0)
        }
        
        // Pad to MAX_SEQUENCE_LENGTH
        while (tokens.size < MAX_SEQUENCE_LENGTH) {
            tokens.add(0) // PAD token
        }
        
        return tokens.take(MAX_SEQUENCE_LENGTH).toIntArray()
    }
    
    private var modelTrainer: ModelTrainer? = null
    
    fun setModelTrainer(trainer: ModelTrainer) {
        this.modelTrainer = trainer
    }
    
    /**
     * Predict intent from text input
     */
    fun predictIntent(
        screenText: String,
        currentPackage: String?,
        userQuery: String? = null
    ): IntentLabel {
        val combinedText = buildString {
            append(screenText)
            if (userQuery != null) {
                append(" ").append(userQuery)
            }
            if (currentPackage != null) {
                append(" ").append(currentPackage)
            }
        }
        
        // First check for custom user-trained intents
        modelTrainer?.let { trainer ->
            val customResult = trainer.predictCustomIntent(combinedText, currentPackage)
            if (customResult != null) {
                // Return a special label for custom intents
                // We'll handle this in getGuidanceSteps
                return IntentLabel.UNKNOWN // Will be handled specially
            }
        }
        
        // If model is loaded, use it
        interpreter?.let { model ->
            return predictWithModel(combinedText, model)
        }
        
        // Fallback to rule-based prediction
        return predictWithRules(combinedText, currentPackage)
    }
    
    /**
     * Get guidance steps - checks for custom user guides first
     */
    fun getGuidanceStepsWithCustom(
        intent: IntentLabel,
        screenText: String,
        currentPackage: String?
    ): List<String> {
        // Check for custom user guides first
        modelTrainer?.let { trainer ->
            val customResult = trainer.predictCustomIntent(screenText, currentPackage)
            if (customResult != null) {
                return customResult.second // Return custom steps
            }
        }
        
        // Use built-in guidance
        return getGuidanceSteps(intent)
    }
    
    /**
     * Predict using TensorFlow Lite model
     */
    private fun predictWithModel(text: String, model: Interpreter): IntentLabel {
        try {
            val tokens = tokenize(text)
            val inputBuffer = Array(1) { tokens }
            val numClasses = IntentLabel.values().size
            val outputBuffer = Array(1) { FloatArray(numClasses) }
            
            model.run(inputBuffer, outputBuffer)
            
            val predictions = outputBuffer[0]
            val maxIndex = predictions.indices.maxByOrNull { predictions[it] } ?: 10
            
            return IntentLabel.values().find { it.id == maxIndex } ?: IntentLabel.UNKNOWN
        } catch (e: Exception) {
            android.util.Log.e("MobileGemmaModel", "Model prediction error", e)
            return predictWithRules(text, null)
        }
    }
    
    /**
     * Rule-based fallback prediction
     */
    private fun predictWithRules(text: String, packageName: String?): IntentLabel {
        val lowerText = text.lowercase()
        val isTwitter = packageName?.contains("twitter") == true || lowerText.contains("twitter")
        val isFacebook = packageName?.contains("facebook") == true || lowerText.contains("facebook")
        val isWhatsApp = packageName?.contains("whatsapp") == true || lowerText.contains("whatsapp")
        val isInstagram = packageName?.contains("instagram") == true || lowerText.contains("instagram")
        
        return when {
            // Twitter
            lowerText.contains("open") && isTwitter -> IntentLabel.OPEN_TWITTER
            (lowerText.contains("post") || lowerText.contains("tweet") || lowerText.contains("publish")) && isTwitter -> 
                IntentLabel.POST_TWITTER
            (lowerText.contains("like") || lowerText.contains("heart")) && isTwitter -> 
                IntentLabel.LIKE_TWITTER
            (lowerText.contains("chat") || lowerText.contains("message") || lowerText.contains("dm")) && isTwitter -> 
                IntentLabel.CHAT_TWITTER
            
            // Facebook
            lowerText.contains("open") && isFacebook -> IntentLabel.OPEN_FACEBOOK
            (lowerText.contains("post") || lowerText.contains("share")) && isFacebook -> 
                IntentLabel.POST_FACEBOOK
            (lowerText.contains("like") || lowerText.contains("thumbs")) && isFacebook -> 
                IntentLabel.LIKE_FACEBOOK
            (lowerText.contains("chat") || lowerText.contains("message") || lowerText.contains("messenger")) && isFacebook -> 
                IntentLabel.CHAT_FACEBOOK
            
            // WhatsApp
            lowerText.contains("open") && isWhatsApp -> IntentLabel.OPEN_WHATSAPP
            (lowerText.contains("send") || lowerText.contains("message")) && isWhatsApp -> 
                IntentLabel.SEND_WHATSAPP
            (lowerText.contains("group") || lowerText.contains("create group")) && isWhatsApp -> 
                IntentLabel.GROUP_WHATSAPP
            lowerText.contains("status") && isWhatsApp -> IntentLabel.STATUS_WHATSAPP
            
            // Instagram
            lowerText.contains("open") && isInstagram -> IntentLabel.OPEN_INSTAGRAM
            (lowerText.contains("post") || lowerText.contains("photo") || lowerText.contains("picture")) && isInstagram -> 
                IntentLabel.POST_INSTAGRAM
            (lowerText.contains("story") || lowerText.contains("stories")) && isInstagram -> 
                IntentLabel.STORY_INSTAGRAM
            (lowerText.contains("like") || lowerText.contains("heart")) && isInstagram -> 
                IntentLabel.LIKE_INSTAGRAM
            (lowerText.contains("chat") || lowerText.contains("message") || lowerText.contains("dm")) && isInstagram -> 
                IntentLabel.CHAT_INSTAGRAM
            
            // General
            lowerText.contains("search") -> IntentLabel.SEARCH
            lowerText.contains("follow") -> IntentLabel.FOLLOW
            else -> IntentLabel.UNKNOWN
        }
    }
    
    /**
     * Get guidance steps for predicted intent
     */
    fun getGuidanceSteps(intent: IntentLabel): List<String> {
        return when (intent) {
            IntentLabel.OPEN_TWITTER -> listOf(
                "1. Open Twitter (X) app from your app drawer",
                "2. Wait for the app to load completely",
                "3. You'll see your Twitter feed with latest tweets"
            )
            IntentLabel.POST_TWITTER -> listOf(
                "1. Look for the '+' or 'Compose' button (usually at bottom right corner)",
                "2. Tap the compose button to open tweet composer",
                "3. Type your tweet in the text box (280 characters max)",
                "4. You can add images, GIFs, or polls using icons above keyboard",
                "5. Tap 'Tweet' or 'Post' button when ready",
                "6. Your tweet will be published to your feed!"
            )
            IntentLabel.LIKE_TWITTER -> listOf(
                "1. Scroll through your Twitter feed",
                "2. Find a tweet you want to like",
                "3. Look for the heart icon below the tweet",
                "4. Tap the heart icon once",
                "5. The heart will turn red when liked",
                "6. Tap again to unlike if needed"
            )
            IntentLabel.CHAT_TWITTER -> listOf(
                "1. Tap the 'Messages' icon (envelope icon, usually at bottom navigation)",
                "2. Tap 'New Message' button (usually top right) or select existing conversation",
                "3. Search for the person you want to message",
                "4. Type your message in the text box at bottom",
                "5. Tap 'Send' button (paper plane icon)",
                "6. Your message will be sent instantly!"
            )
            IntentLabel.OPEN_FACEBOOK -> listOf(
                "1. Open Facebook app from your app drawer",
                "2. Wait for the app to load",
                "3. You'll see your Facebook News Feed"
            )
            IntentLabel.POST_FACEBOOK -> listOf(
                "1. Look for 'What's on your mind?' text box at top of feed",
                "2. Tap on the text box to start writing",
                "3. Type your post content",
                "4. You can add photos, videos, or check-ins using icons",
                "5. Choose audience (Public, Friends, etc.) if needed",
                "6. Tap 'Post' button when ready",
                "7. Your post will appear on your timeline!"
            )
            IntentLabel.LIKE_FACEBOOK -> listOf(
                "1. Scroll through your Facebook feed",
                "2. Find a post you want to like",
                "3. Look for the 'Like' button (thumbs up icon) below the post",
                "4. Tap the 'Like' button",
                "5. The button will turn blue when liked",
                "6. You can also choose other reactions (Love, Haha, etc.)"
            )
            IntentLabel.CHAT_FACEBOOK -> listOf(
                "1. Tap the 'Messenger' icon (chat bubble icon, usually top right)",
                "2. Tap 'New Message' or select an existing conversation",
                "3. Search for the person you want to message",
                "4. Type your message in the text box at bottom",
                "5. Tap 'Send' button (paper plane icon)",
                "6. Your message will be delivered!"
            )
            IntentLabel.SEARCH -> listOf(
                "1. Look for the search icon (magnifying glass) in the app",
                "2. Tap the search icon",
                "3. Type what you want to search for",
                "4. Tap on a result to view it"
            )
            IntentLabel.FOLLOW -> listOf(
                "1. Find the profile or page you want to follow",
                "2. Look for the 'Follow' button on their profile",
                "3. Tap the 'Follow' button",
                "4. You're now following! You'll see their updates"
            )
            IntentLabel.OPEN_WHATSAPP -> listOf(
                "1. Open WhatsApp app from your app drawer",
                "2. Wait for the app to load",
                "3. You'll see your chat list with all conversations"
            )
            IntentLabel.SEND_WHATSAPP -> listOf(
                "1. Tap on a contact or chat from your chat list",
                "2. Or tap the 'New Chat' button (usually bottom right)",
                "3. Select a contact to message",
                "4. Type your message in the text box at bottom",
                "5. Tap the 'Send' button (paper plane icon) or press Enter",
                "6. You can also attach photos, videos, or documents using the '+' icon"
            )
            IntentLabel.GROUP_WHATSAPP -> listOf(
                "1. Tap the three dots menu (top right) or 'New Chat'",
                "2. Select 'New Group'",
                "3. Choose contacts to add to the group",
                "4. Tap the arrow/checkmark to continue",
                "5. Enter a group name",
                "6. Optionally add a group photo",
                "7. Tap 'Create' to finish",
                "8. Your group is ready! Start chatting"
            )
            IntentLabel.STATUS_WHATSAPP -> listOf(
                "1. Tap the 'Status' tab at the top (next to Chats)",
                "2. Tap the '+' icon or 'My Status'",
                "3. Choose to take a photo/video or select from gallery",
                "4. Add text, stickers, or drawings if desired",
                "5. Tap the 'Send' button",
                "6. Your status will be visible for 24 hours"
            )
            IntentLabel.OPEN_INSTAGRAM -> listOf(
                "1. Open Instagram app from your app drawer",
                "2. Wait for the app to load",
                "3. You'll see your Instagram feed with posts"
            )
            IntentLabel.POST_INSTAGRAM -> listOf(
                "1. Tap the '+' icon at the bottom center (or top right)",
                "2. Select 'Post' from the options",
                "3. Choose a photo or video from your gallery",
                "4. Edit your photo (filters, adjustments) if desired",
                "5. Tap 'Next'",
                "6. Write a caption for your post",
                "7. Add location, tag people, or adjust settings",
                "8. Tap 'Share' to publish your post"
            )
            IntentLabel.STORY_INSTAGRAM -> listOf(
                "1. Tap the '+' icon at the bottom center",
                "2. Select 'Story' from the options",
                "3. Take a photo/video or choose from gallery",
                "4. Add text, stickers, GIFs, or drawings",
                "5. You can also add music or location",
                "6. Tap 'Your Story' to share",
                "7. Your story will be visible for 24 hours"
            )
            IntentLabel.LIKE_INSTAGRAM -> listOf(
                "1. Scroll through your Instagram feed",
                "2. Find a post you want to like",
                "3. Look for the heart icon below the post",
                "4. Tap the heart icon once",
                "5. The heart will turn red when liked",
                "6. You can also double-tap the post to like it"
            )
            IntentLabel.CHAT_INSTAGRAM -> listOf(
                "1. Tap the 'Messages' icon (paper plane icon, usually top right)",
                "2. Tap 'New Message' or select an existing conversation",
                "3. Search for the person you want to message",
                "4. Type your message in the text box at bottom",
                "5. Tap 'Send' button",
                "6. You can also send photos, videos, or voice messages"
            )
            IntentLabel.UNKNOWN -> listOf(
                "I'm here to help guide you!",
                "Try asking: 'How to post on Twitter?' or 'How to send WhatsApp message?'"
            )
        }
    }
    
    fun close() {
        interpreter?.close()
        interpreter = null
    }
}

