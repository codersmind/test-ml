package com.mlguide.app.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.mlguide.app.R
import com.mlguide.app.training.CustomGuide
import com.mlguide.app.training.UserTrainingData

class MyGuidesActivity : AppCompatActivity() {

    private lateinit var lvGuides: ListView
    private lateinit var btnBack: Button
    private val userTrainingData = UserTrainingData(this)
    private var guides = mutableListOf<CustomGuide>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_guides)

        initViews()
        loadGuides()
        setupClickListeners()
    }

    private fun initViews() {
        lvGuides = findViewById(R.id.lvGuides)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        lvGuides.setOnItemClickListener { _, _, position, _ ->
            showGuideDetails(guides[position])
        }

        lvGuides.setOnItemLongClickListener { _, _, position, _ ->
            showDeleteDialog(guides[position])
            true
        }
    }

    private fun loadGuides() {
        guides = userTrainingData.getCustomGuides().toMutableList()
        
        if (guides.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "No custom guides yet.\nCreate one to train the AI!"
                textSize = 16f
                gravity = android.view.Gravity.CENTER
                setPadding(0, 100, 0, 0)
            }
            lvGuides.emptyView = emptyView
        } else {
            val adapter = object : BaseAdapter() {
                override fun getCount(): Int = guides.size
                override fun getItem(position: Int): CustomGuide = guides[position]
                override fun getItemId(position: Int): Long = position.toLong()
                
                override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup?): android.view.View {
                    val view = convertView ?: this@MyGuidesActivity.layoutInflater.inflate(
                        android.R.layout.simple_list_item_2,
                        parent,
                        false
                    )
                    val text1 = view.findViewById<TextView>(android.R.id.text1)
                    val text2 = view.findViewById<TextView>(android.R.id.text2)
                    
                    val guide = guides[position]
                    text1.text = guide.intentText
                    text2.text = "${guide.steps.size} steps • ${getAppName(guide.appPackage)}"
                    
                    return view
                }
            }
            lvGuides.adapter = adapter
        }
    }

    private fun getAppName(packageName: String?): String {
        return when {
            packageName?.contains("whatsapp") == true -> "WhatsApp"
            packageName?.contains("instagram") == true -> "Instagram"
            packageName?.contains("twitter") == true -> "Twitter"
            packageName?.contains("facebook") == true -> "Facebook"
            else -> "Any App"
        }
    }

    private fun showGuideDetails(guide: CustomGuide) {
        val stepsText = guide.steps.joinToString("\n\n")
        
        AlertDialog.Builder(this)
            .setTitle(guide.intentText)
            .setMessage("Steps:\n\n$stepsText")
            .setPositiveButton("OK", null)
            .setNeutralButton("Delete") { _, _ ->
                showDeleteDialog(guide)
            }
            .show()
    }

    private fun showDeleteDialog(guide: CustomGuide) {
        AlertDialog.Builder(this)
            .setTitle("Delete Guide?")
            .setMessage("Are you sure you want to delete '${guide.intentText}'?")
            .setPositiveButton("Delete") { _, _ ->
                userTrainingData.deleteCustomGuide(guide.id)
                loadGuides()
                Toast.makeText(this, "Guide deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

