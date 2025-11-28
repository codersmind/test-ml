package com.mlguide.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.mlguide.app.ml.MobileGemmaModel
import com.mlguide.app.service.AppDetectionService
import com.mlguide.app.service.GuidanceOverlayService
import com.mlguide.app.ui.CreateGuideActivity
import com.mlguide.app.ui.MyGuidesActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnEnableAccessibility: Button
    private lateinit var btnEnableOverlay: Button
    private lateinit var btnStartGuidance: Button
    private lateinit var btnStopGuidance: Button
    private lateinit var btnGuideTwitter: Button
    private lateinit var btnGuideFacebook: Button
    private lateinit var btnGuideWhatsApp: Button
    private lateinit var btnGuideInstagram: Button
    private lateinit var btnCreateGuide: Button
    private lateinit var btnMyGuides: Button

    private var isGuidanceActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
        checkPermissions()
    }

    private fun initViews() {
        tvStatus = findViewById(R.id.tvStatus)
        btnEnableAccessibility = findViewById(R.id.btnEnableAccessibility)
        btnEnableOverlay = findViewById(R.id.btnEnableOverlay)
        btnStartGuidance = findViewById(R.id.btnStartGuidance)
        btnStopGuidance = findViewById(R.id.btnStopGuidance)
        btnGuideTwitter = findViewById(R.id.btnGuideTwitter)
        btnGuideFacebook = findViewById(R.id.btnGuideFacebook)
        btnGuideWhatsApp = findViewById(R.id.btnGuideWhatsApp)
        btnGuideInstagram = findViewById(R.id.btnGuideInstagram)
        btnCreateGuide = findViewById(R.id.btnCreateGuide)
        btnMyGuides = findViewById(R.id.btnMyGuides)
    }

    private fun setupClickListeners() {
        btnEnableAccessibility.setOnClickListener {
            openAccessibilitySettings()
        }

        btnEnableOverlay.setOnClickListener {
            requestOverlayPermission()
        }

        btnStartGuidance.setOnClickListener {
            startGuidanceService()
        }

        btnStopGuidance.setOnClickListener {
            stopGuidanceService()
        }

        btnGuideTwitter.setOnClickListener {
            showTwitterGuidance()
        }

        btnGuideFacebook.setOnClickListener {
            showFacebookGuidance()
        }

        btnGuideWhatsApp.setOnClickListener {
            showWhatsAppGuidance()
        }

        btnGuideInstagram.setOnClickListener {
            showInstagramGuidance()
        }

        btnCreateGuide.setOnClickListener {
            val intent = Intent(this, CreateGuideActivity::class.java)
            startActivity(intent)
        }

        btnMyGuides.setOnClickListener {
            val intent = Intent(this, MyGuidesActivity::class.java)
            startActivity(intent)
        }
    }

    private fun checkPermissions() {
        val isAccessibilityEnabled = isAccessibilityServiceEnabled()
        val hasOverlayPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }

        btnStartGuidance.isEnabled = isAccessibilityEnabled && hasOverlayPermission

        if (isAccessibilityEnabled && hasOverlayPermission) {
            tvStatus.text = getString(R.string.status_active)
        } else {
            tvStatus.text = getString(R.string.status_inactive)
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val accessibilityManager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        )
        
        return enabledServices.any { 
            it.resolveInfo.serviceInfo.packageName == packageName 
        }
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
        Toast.makeText(this, "Please enable 'ML Guide Assistant' in Accessibility settings", Toast.LENGTH_LONG).show()
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
                Toast.makeText(this, "Please enable 'Display over other apps' permission", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Overlay permission already granted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startGuidanceService() {
        val intent = Intent(this, GuidanceOverlayService::class.java).apply {
            action = GuidanceOverlayService.ACTION_START
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        
        isGuidanceActive = true
        btnStartGuidance.isEnabled = false
        btnStopGuidance.isEnabled = true
        Toast.makeText(this, "Guidance service started", Toast.LENGTH_SHORT).show()
    }

    private fun stopGuidanceService() {
        val intent = Intent(this, GuidanceOverlayService::class.java).apply {
            action = GuidanceOverlayService.ACTION_STOP
        }
        stopService(intent)
        
        isGuidanceActive = false
        btnStartGuidance.isEnabled = true
        btnStopGuidance.isEnabled = false
        Toast.makeText(this, "Guidance service stopped", Toast.LENGTH_SHORT).show()
    }

    private fun showTwitterGuidance() {
        val gemmaModel = MobileGemmaModel(this)
        val intent = MobileGemmaModel.IntentLabel.POST_TWITTER
        val steps = gemmaModel.getGuidanceSteps(intent)
        
        val serviceIntent = Intent(this, GuidanceOverlayService::class.java).apply {
            action = GuidanceOverlayService.ACTION_SHOW_GUIDANCE
            putExtra(GuidanceOverlayService.EXTRA_INTENT, intent)
            putStringArrayListExtra(GuidanceOverlayService.EXTRA_STEPS, ArrayList(steps))
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun showFacebookGuidance() {
        val gemmaModel = MobileGemmaModel(this)
        val intent = MobileGemmaModel.IntentLabel.POST_FACEBOOK
        val steps = gemmaModel.getGuidanceSteps(intent)
        
        val serviceIntent = Intent(this, GuidanceOverlayService::class.java).apply {
            action = GuidanceOverlayService.ACTION_SHOW_GUIDANCE
            putExtra(GuidanceOverlayService.EXTRA_INTENT, intent)
            putStringArrayListExtra(GuidanceOverlayService.EXTRA_STEPS, ArrayList(steps))
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun showWhatsAppGuidance() {
        val gemmaModel = MobileGemmaModel(this)
        val intent = MobileGemmaModel.IntentLabel.SEND_WHATSAPP
        val steps = gemmaModel.getGuidanceSteps(intent)
        
        val serviceIntent = Intent(this, GuidanceOverlayService::class.java).apply {
            action = GuidanceOverlayService.ACTION_SHOW_GUIDANCE
            putExtra(GuidanceOverlayService.EXTRA_INTENT, intent)
            putStringArrayListExtra(GuidanceOverlayService.EXTRA_STEPS, ArrayList(steps))
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun showInstagramGuidance() {
        val gemmaModel = MobileGemmaModel(this)
        val intent = MobileGemmaModel.IntentLabel.POST_INSTAGRAM
        val steps = gemmaModel.getGuidanceSteps(intent)
        
        val serviceIntent = Intent(this, GuidanceOverlayService::class.java).apply {
            action = GuidanceOverlayService.ACTION_SHOW_GUIDANCE
            putExtra(GuidanceOverlayService.EXTRA_INTENT, intent)
            putStringArrayListExtra(GuidanceOverlayService.EXTRA_STEPS, ArrayList(steps))
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    override fun onResume() {
        super.onResume()
        checkPermissions()
    }
}

