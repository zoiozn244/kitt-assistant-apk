package com.example.kittassistent

import com.example.kittassistent.R
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.example.kittassistent.ApiSettingsActivity


private const val PREFS_NAME = "ai_prefs"
private const val KEY_API = "api_key"

private fun Context.getSavedApiKey(): String = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_API, "") ?: ""

private fun Context.saveApiKey(key: String) {
    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_API, key).apply()
}

private fun detectaIaAtiva(key: String): String = when {
    key.startsWith("AIza") -> "Google Gemini AI"
    key.startsWith("sk-") -> "OPENAI / Compatível"
    key.isNotBlank() -> "Modelo Personalizado"
    else -> "Nenhuma configurada"
}

class MainActivity : AppCompatActivity() {

    private lateinit var tvActiveAiStatus: TextView
    private lateinit var btnApiKeyConfig: MaterialButton
    private lateinit var tvResultado: TextView
    private lateinit var btnOuvir: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvActiveAiStatus = findViewById(R.id.tvActiveAiStatus)
        btnApiKeyConfig = findViewById(R.id.btnApiKeyConfig)
        tvResultado = findViewById(R.id.tvResultado)
        btnOuvir = findViewById(R.id.btnOuvir)

        atualizarStatusIa()

        btnApiKeyConfig.setOnClickListener {
            startActivity(Intent(this, ApiSettingsActivity::class.java))
        }

        btnOuvir.setOnClickListener {
            val apiKey = getSavedApiKey()
            if (apiKey.isBlank()) {
                Toast.makeText(this, "Configure uma API Key primeiro.", Toast.LENGTH_SHORT).show()
            } else {
                tvResultado.text = "Ouvindo... (${detectaIaAtiva(apiKey)})"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        atualizarStatusIa()
    }

    private fun atualizarStatusIa() {
        val apiKey = getSavedApiKey()
        tvActiveAiStatus.text = "IA Ativa: ${detectaIaAtiva(apiKey)}"
    }
}
