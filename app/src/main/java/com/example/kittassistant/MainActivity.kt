// MainActivity.kt + ApiSettingsActivity.kt (Código Unificado)
package com.example.kittassistent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

private const val PREFS_NAME = "ai_prefs"
private const val KEY_API = "api_key"

private fun Context.getSavedApiKey(): String =
    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_API, "").orEmpty()

private fun Context.saveApiKey(key: String) {
    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_API, key).apply()
}

private fun detectarIaAtiva(key: String): String = when {
    key.startsWith("AIza") -&gt; "Google Gemini AI"
    key.startsWith("sk-") -&gt; "OpenAI / Compatível"
    key.isNotBlank() -&gt; "Modelo Personalizado"
    else -&gt; "Nenhuma configurada"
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

        btnApiKeyConfig.setOnClickListener {
            startActivity(Intent(this, ApiSettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val activeAi = detectarIaAtiva(getSavedApiKey())
        tvActiveAiStatus.text = "IA Ativa: $activeAi"
    }
}

class ApiSettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_settings)

        val tvSettingsActiveAi = findViewById&lt;TextView&gt;(R.id.tvSettingsActiveAi)
        val etApiKey = findViewById&lt;TextInputEditText&gt;(R.id.etApiKey)
        val btnSaveApiKey = findViewById&lt;MaterialButton&gt;(R.id.btnSaveApiKey)

        val savedKey = getSavedApiKey()
        etApiKey.setText(savedKey)
        tvSettingsActiveAi.text = "IA Ativa: ${detectarIaAtiva(savedKey)}"

        btnSaveApiKey.setOnClickListener {
            val newKey = etApiKey.text?.toString()?.trim().orEmpty()
            saveApiKey(newKey)
            tvSettingsActiveAi.text = "IA Ativa: ${detectarIaAtiva(newKey)}"
            Toast.makeText(this, "API Key salva!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
