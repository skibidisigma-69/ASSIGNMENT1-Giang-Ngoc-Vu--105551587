package com.example.gymnastic

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var txtScore: TextView
    private lateinit var txtElement: TextView
    private lateinit var btnPerform: Button
    private lateinit var btnDeduction: Button
    private lateinit var btnReset: Button
    private lateinit var btnLang: Button
    private var score = 0
    private var currentElement = 1
    private var hasDeduction = false
    private var routineComplete = false


    override fun onCreate(savedInstanceState: Bundle?) {
        val lang = getSharedPreferences("settings", MODE_PRIVATE)
            .getString("lang", "vi") ?: "vi"
        setLocale(lang, false)

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtScore = findViewById(R.id.txtScore)
        txtElement = findViewById(R.id.txtElement)
        btnPerform = findViewById(R.id.btnPerform)
        btnDeduction = findViewById(R.id.btnDeduction)
        btnReset = findViewById(R.id.btnReset)
        btnLang = findViewById(R.id.btnLang)

        btnLang.setOnClickListener (this)
        btnPerform.setOnClickListener(this)
        btnDeduction.setOnClickListener(this)
        btnReset.setOnClickListener(this)

        if (savedInstanceState != null) {
            score = savedInstanceState.getInt("score")
            currentElement = savedInstanceState.getInt("element")
            hasDeduction = savedInstanceState.getBoolean("deduction")
            routineComplete = savedInstanceState.getBoolean("complete")
        }

        updateUI()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnPerform -> performAction()
            R.id.btnDeduction -> deductionAction()
            R.id.btnReset -> resetAction()
            R.id.btnLang -> changelanguageAction()
        }
    }
private fun changelanguageAction() {
    val currentLang = getCurrentLang()
    val newLang = if (currentLang == "vi") "en" else "vi"
    setLocale(newLang)
}
    private fun performAction() {
        Log.d("GYM_APP", "Perform clicked")
        if (routineComplete || hasDeduction) return

        val addedScore = when (currentElement) {
            in 1..3 -> 1
            in 4..7 -> 2
            in 8..10 -> 3
            else -> 0
        }

        score = (score + addedScore).coerceIn(0, 20)

        if (currentElement == 10) {
            routineComplete = true
            Toast.makeText(this, getString(R.string.routine_complete), Toast.LENGTH_SHORT).show()
        } else {
            currentElement++
        }

        updateUI()
    }

    private fun deductionAction() {
        Log.d("GYM_APP", "Deduction clicked")
        if (currentElement <= 1 || hasDeduction || routineComplete) return

        score = (score - 2).coerceIn(0, 20)
        hasDeduction = true

        Toast.makeText(this, getString(R.string.deduction_taken), Toast.LENGTH_SHORT).show()
        updateUI()
    }

    private fun resetAction() {
        Log.d("GYM_APP", "Reset clicked")
        score = 0
        currentElement = 1
        hasDeduction = false
        routineComplete = false
        updateUI()
    }
    private fun getCurrentLang(): String {
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        return prefs.getString("lang", "vi") ?: "vi"
    }
    private fun setLocale(lang: String, recreateActivity: Boolean = true) {
        val locale = java.util.Locale(lang)
        java.util.Locale.setDefault(locale)
        Log.d("GYM_APP", "Language set to $lang")
        val config = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)


        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        prefs.edit().putString("lang", lang).apply()

        if (recreateActivity) recreate()
    }
    private fun updateUI() {
        txtScore.text = score.toString()
        txtElement.text = getString(R.string.element, currentElement)

        when (currentElement) {
            in 1..3 -> txtScore.setTextColor(Color.BLUE)
            in 4..7 -> txtScore.setTextColor(Color.GREEN)
            in 8..10 -> txtScore.setTextColor(Color.rgb(255, 165, 0))
        }
        Log.d("GYM_APP", "Score: $score, Element: $currentElement")

        btnPerform.isEnabled = !hasDeduction && !routineComplete
        btnDeduction.isEnabled = currentElement > 1 && !hasDeduction && !routineComplete
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("score", score)
        outState.putInt("element", currentElement)
        outState.putBoolean("deduction", hasDeduction)
        outState.putBoolean("complete", routineComplete)
        super.onSaveInstanceState(outState)
    }
}