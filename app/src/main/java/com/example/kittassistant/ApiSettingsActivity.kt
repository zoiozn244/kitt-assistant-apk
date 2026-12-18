package com.example.kittassistent

import com.example.kittassistent.R
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Context


private const val PREFS_NAME = "ai_prefs"
private const val KEY_API = "api_key"

private fun Context.getSavedApiKey(): String = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_API, "") ?: ""

private fun Context.saveApiKey(key: String) {
    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putString(KEY_API, key).apply()
}

class ApiSettingsActivity : AppCompatActivity() {

    private lateinit var etApiKey: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_settings)

        etApiKey = findViewById(R.id.etApiKey)
        btnSave = findViewById(R.id.btnSave)

        val currentKey = getSavedApiKey()
        etApiKey.setText(currentKey)

        btnSave.setOnClickListener {
            val newKey = etApiKey.text.toString()
            saveApiKey(newKey)
            Toast.makeText(this, "API Key salva com sucesso!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
