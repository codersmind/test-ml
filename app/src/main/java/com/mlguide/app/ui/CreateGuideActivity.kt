package com.mlguide.app.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.mlguide.app.R
import com.mlguide.app.ml.MobileGemmaModel
import com.mlguide.app.service.AppDetectionService
import com.mlguide.app.training.CustomGuide
import com.mlguide.app.training.UserTrainingData
import java.util.*

class CreateGuideActivity : AppCompatActivity() {

    private lateinit var etIntentText: EditText
    private lateinit var etStep1: EditText
    private lateinit var etStep2: EditText
    private lateinit var etStep3: EditText
    private lateinit var etStep4: EditText
    private lateinit var etStep5: EditText
    private lateinit var btnAddStep: Button
    private lateinit var btnSave: Button
    private lateinit var tvCurrentApp: TextView
    private lateinit var llSteps: LinearLayout
    
    private val stepEditTexts = mutableListOf<EditText>()
    private val userTrainingData = UserTrainingData(this)
    private var currentPackage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_guide)

        initViews()
        setupClickListeners()
        detectCurrentApp()
    }

    private fun initViews() {
        etIntentText = findViewById(R.id.etIntentText)
        etStep1 = findViewById(R.id.etStep1)
        etStep2 = findViewById(R.id.etStep2)
        etStep3 = findViewById(R.id.etStep3)
        etStep4 = findViewById(R.id.etStep4)
        etStep5 = findViewById(R.id.etStep5)
        btnAddStep = findViewById(R.id.btnAddStep)
        btnSave = findViewById(R.id.btnSave)
        tvCurrentApp = findViewById(R.id.tvCurrentApp)
        llSteps = findViewById(R.id.llSteps)
        
        stepEditTexts.addAll(listOf(etStep1, etStep2, etStep3, etStep4, etStep5))
    }

    private fun setupClickListeners() {
        btnAddStep.setOnClickListener {
            addNewStepField()
        }

        btnSave.setOnClickListener {
            saveCustomGuide()
        }
    }

    private fun detectCurrentApp() {
        currentPackage = AppDetectionService.instance?.getCurrentPackage()
        val appName = when {
            currentPackage?.contains("whatsapp") == true -> "WhatsApp"
            currentPackage?.contains("instagram") == true -> "Instagram"
            currentPackage?.contains("twitter") == true -> "Twitter"
            currentPackage?.contains("facebook") == true -> "Facebook"
            else -> "Unknown App"
        }
        tvCurrentApp.text = "Current App: $appName"
    }

    private fun addNewStepField() {
        val newStep = EditText(this).apply {
            hint = "Step ${stepEditTexts.size + 1}"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 8, 0, 8)
            }
        }
        stepEditTexts.add(newStep)
        llSteps.addView(newStep)
    }

    private fun saveCustomGuide() {
        val intentText = etIntentText.text.toString().trim()
        if (intentText.isEmpty()) {
            Toast.makeText(this, "Please enter what you want to guide (e.g., 'How to make WhatsApp status')", Toast.LENGTH_LONG).show()
            return
        }

        val steps = stepEditTexts
            .map { it.text.toString().trim() }
            .filter { it.isNotEmpty() }
            .mapIndexed { index, step -> "${index + 1}. $step" }

        if (steps.isEmpty()) {
            Toast.makeText(this, "Please add at least one step", Toast.LENGTH_SHORT).show()
            return
        }

        val guide = CustomGuide(
            id = UUID.randomUUID().toString(),
            appPackage = currentPackage,
            intentText = intentText,
            steps = steps
        )

        userTrainingData.saveCustomGuide(guide)
        
        // Generate training examples
        val trainingExamples = userTrainingData.generateTrainingExamplesFromGuides()
        trainingExamples.forEach { example ->
            userTrainingData.saveTrainingExample(example)
        }

        Toast.makeText(this, "Guide saved! The AI will learn from this.", Toast.LENGTH_LONG).show()
        
        // Optionally trigger model training
        triggerModelTraining()
        
        finish()
    }

    private fun triggerModelTraining() {
        // This will be handled by the training service
        // For now, just save the data - model will use it on next prediction
        Toast.makeText(this, "Training data saved. Model will learn from this!", Toast.LENGTH_SHORT).show()
    }
}

