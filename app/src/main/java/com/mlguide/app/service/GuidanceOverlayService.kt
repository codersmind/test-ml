package com.mlguide.app.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.mlguide.app.MainActivity
import com.mlguide.app.R
import com.mlguide.app.ml.MobileGemmaModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Foreground service that shows guidance overlay on screen
 */
class GuidanceOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var isShowing = false
    private var currentIntent: MobileGemmaModel.IntentLabel? = null
    private var currentStepIndex = 0
    private var guidanceSteps = listOf<String>()

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        
        // Listen to app detection
        AppDetectionService.onAppDetected = { packageName, screenText ->
            handleAppDetected(packageName, screenText)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startGuidance()
            ACTION_STOP -> stopGuidance()
            ACTION_SHOW_GUIDANCE -> {
                val intentType = intent.getSerializableExtra(EXTRA_INTENT) as? MobileGemmaModel.IntentLabel
                val steps = intent.getStringArrayListExtra(EXTRA_STEPS) ?: emptyList()
                showGuidance(intentType, steps)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun handleAppDetected(packageName: String?, screenText: String) {
        CoroutineScope(Dispatchers.Main).launch {
            val classifier = AppDetectionService.instance?.getIntentClassifier()
            classifier?.let {
                val intent = it.classifyIntent(packageName, screenText)
                // Check for custom guides first, then fallback to built-in
                val steps = it.getGuidanceSteps(intent, screenText, packageName)
                showGuidance(intent, steps)
            }
        }
    }

    private fun startGuidance() {
        isShowing = true
        // Guidance will be shown when app is detected
    }

    private fun stopGuidance() {
        isShowing = false
        hideOverlay()
    }

    private fun showGuidance(intent: MobileGemmaModel.IntentLabel?, steps: List<String>) {
        if (!isShowing || steps.isEmpty()) return
        
        currentIntent = intent
        guidanceSteps = steps
        currentStepIndex = 0
        
        showOverlay()
        updateOverlayContent()
    }

    private fun showOverlay() {
        if (overlayView != null) return
        
        val layoutInflater = LayoutInflater.from(this)
        overlayView = layoutInflater.inflate(R.layout.guidance_overlay, null)
        
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 200
        }
        
        windowManager?.addView(overlayView, params)
        
        // Setup buttons
        overlayView?.findViewById<Button>(R.id.btnNext)?.setOnClickListener {
            nextStep()
        }
        overlayView?.findViewById<Button>(R.id.btnPrev)?.setOnClickListener {
            previousStep()
        }
        overlayView?.findViewById<Button>(R.id.btnClose)?.setOnClickListener {
            hideOverlay()
        }
    }

    private fun hideOverlay() {
        overlayView?.let {
            windowManager?.removeView(it)
            overlayView = null
        }
        currentStepIndex = 0
    }

    private fun updateOverlayContent() {
        overlayView?.let { view ->
            val stepText = view.findViewById<TextView>(R.id.tvStepText)
            val stepCounter = view.findViewById<TextView>(R.id.tvStepCounter)
            val btnPrev = view.findViewById<Button>(R.id.btnPrev)
            val btnNext = view.findViewById<Button>(R.id.btnNext)
            
            if (currentStepIndex < guidanceSteps.size) {
                stepText?.text = guidanceSteps[currentStepIndex]
                stepCounter?.text = "Step ${currentStepIndex + 1} of ${guidanceSteps.size}"
                
                btnPrev?.isEnabled = currentStepIndex > 0
                btnNext?.isEnabled = currentStepIndex < guidanceSteps.size - 1
            }
        }
    }

    private fun nextStep() {
        if (currentStepIndex < guidanceSteps.size - 1) {
            currentStepIndex++
            updateOverlayContent()
        }
    }

    private fun previousStep() {
        if (currentStepIndex > 0) {
            currentStepIndex--
            updateOverlayContent()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Guidance Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows guidance overlay for app usage"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
            val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_IMMUTABLE
            } else {
                0
            }
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ML Guide Assistant")
            .setContentText("Guidance service is running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        hideOverlay()
        AppDetectionService.onAppDetected = null
    }

    companion object {
        const val ACTION_START = "com.mlguide.app.START_GUIDANCE"
        const val ACTION_STOP = "com.mlguide.app.STOP_GUIDANCE"
        const val ACTION_SHOW_GUIDANCE = "com.mlguide.app.SHOW_GUIDANCE"
        const val EXTRA_INTENT = "intent"
        const val EXTRA_STEPS = "steps"
        private const val CHANNEL_ID = "guidance_service_channel"
        private const val NOTIFICATION_ID = 1
    }
}

